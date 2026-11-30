package com.bizauto360.companion;

public class CallLogRequest {
    private String callerNumber;
    private String callType; // INCOMING, OUTGOING, MISSED
    private long durationSeconds;
    private long callTimestamp;

    public CallLogRequest() {}

    public CallLogRequest(String callerNumber, String callType, long durationSeconds, long callTimestamp) {
        this.callerNumber = callerNumber;
        this.callType = callType;
        this.durationSeconds = durationSeconds;
        this.callTimestamp = callTimestamp;
    }

    public String getCallerNumber() { return callerNumber; }
    public void setCallerNumber(String callerNumber) { this.callerNumber = callerNumber; }

    public String getCallType() { return callType; }
    public void setCallType(String callType) { this.callType = callType; }

    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }

    public long getCallTimestamp() { return callTimestamp; }
    public void setCallTimestamp(long callTimestamp) { this.callTimestamp = callTimestamp; }
}
