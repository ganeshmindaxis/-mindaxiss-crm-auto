const mysql = require('mysql2/promise');
const { proto, initAuthCreds, BufferJSON } = require('@whiskeysockets/baileys');

let pool = null;

function getPool() {
  if (!pool) {
    pool = mysql.createPool({
      host: process.env.TIDB_HOST || 'gateway01.ap-southeast-1.prod.aws.tidbcloud.com',
      port: Number(process.env.TIDB_PORT || 4000),
      user: process.env.TIDB_USER || '3jJuf9APAF52TPB.root',
      password: process.env.TIDB_PASSWORD || 'xuTzi3DZy0zya68G',
      database: process.env.TIDB_DATABASE || 'bizauto',
      ssl: {
        minVersion: 'TLSv1.2',
        rejectUnauthorized: true
      },
      waitForConnections: true,
      connectionLimit: 3,
      queueLimit: 0,
      enableKeepAlive: true,
      keepAliveInitialDelay: 10000
    });
  }
  return pool;
}

async function ensureTable(p) {
  await p.query(`
    CREATE TABLE IF NOT EXISTS whatsapp_auth_store (
      session_id VARCHAR(64) NOT NULL,
      key_name VARCHAR(255) NOT NULL,
      value_json LONGTEXT NOT NULL,
      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
      PRIMARY KEY (session_id, key_name)
    )
  `);
}

async function useTiDBAuthState(sessionId = 'default') {
  const p = getPool();
  await ensureTable(p);

  const writeData = async (data, keyName) => {
    const serialized = JSON.stringify(data, BufferJSON.replacer);
    await p.query(
      'INSERT INTO whatsapp_auth_store (session_id, key_name, value_json) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE value_json = VALUES(value_json)',
      [sessionId, keyName, serialized]
    );
  };

  const readData = async (keyName) => {
    try {
      const [rows] = await p.query(
        'SELECT value_json FROM whatsapp_auth_store WHERE session_id = ? AND key_name = ?',
        [sessionId, keyName]
      );
      if (!rows || rows.length === 0) return null;
      return JSON.parse(rows[0].value_json, BufferJSON.reviver);
    } catch (err) {
      console.error('[TiDB Auth] readData error:', keyName, err.message);
      return null;
    }
  };

  const removeData = async (keyName) => {
    try {
      await p.query(
        'DELETE FROM whatsapp_auth_store WHERE session_id = ? AND key_name = ?',
        [sessionId, keyName]
      );
    } catch (err) {
      console.error('[TiDB Auth] removeData error:', keyName, err.message);
    }
  };

  const creds = (await readData('creds.json')) || initAuthCreds();

  return {
    state: {
      creds,
      keys: {
        get: async (type, ids) => {
          const data = {};
          if (!ids || ids.length === 0) return data;
          const keyNames = ids.map((id) => `${type}-${id}`);
          try {
            const placeholders = keyNames.map(() => '?').join(',');
            const [rows] = await p.query(
              `SELECT key_name, value_json FROM whatsapp_auth_store WHERE session_id = ? AND key_name IN (${placeholders})`,
              [sessionId, ...keyNames]
            );
            const map = new Map();
            for (const row of rows) {
              let value = JSON.parse(row.value_json, BufferJSON.reviver);
              if (type === 'app-state-sync-key' && value) {
                value = proto.Message.AppStateSyncKeyData.fromObject(value);
              }
              map.set(row.key_name, value);
            }
            for (const id of ids) {
              data[id] = map.get(`${type}-${id}`) || null;
            }
          } catch (err) {
            console.error('[TiDB Auth] batch get error:', err.message);
          }
          return data;
        },
        set: async (data) => {
          const tasks = [];
          for (const category in data) {
            for (const id in data[category]) {
              const value = data[category][id];
              const keyName = `${category}-${id}`;
              tasks.push(value ? writeData(value, keyName) : removeData(keyName));
            }
          }
          await Promise.all(tasks);
        }
      }
    },
    saveCreds: async () => {
      return writeData(creds, 'creds.json');
    },
    clearSession: async () => {
      await p.query('DELETE FROM whatsapp_auth_store WHERE session_id = ?', [sessionId]);
    }
  };
}

module.exports = { useTiDBAuthState };
