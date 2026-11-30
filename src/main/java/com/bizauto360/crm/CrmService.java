package com.bizauto360.crm;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizauto360.common.context.TenantContext;
import com.bizauto360.common.exception.ResourceNotFoundException;
import com.bizauto360.common.exception.UnauthorizedException;
import com.bizauto360.crm.dto.CrmAnalyticsResponse;
import com.bizauto360.crm.dto.CustomerRequest;
import com.bizauto360.crm.dto.CustomerResponse;
import com.bizauto360.crm.dto.DealRequest;
import com.bizauto360.crm.dto.DealResponse;
import com.bizauto360.crm.dto.LeadRequest;
import com.bizauto360.crm.dto.LeadResponse;
import com.bizauto360.crm.dto.TaskRequest;
import com.bizauto360.crm.dto.TaskResponse;
import com.bizauto360.tenant.Tenant;
import com.bizauto360.tenant.TenantRepository;
import com.bizauto360.user.User;
import com.bizauto360.user.UserRepository;

@Service
public class CrmService {

    private final CustomerRepository customerRepository;
    private final LeadRepository leadRepository;
    private final DealRepository dealRepository;
    private final TaskRepository taskRepository;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;

    public CrmService(
            CustomerRepository customerRepository,
            LeadRepository leadRepository,
            DealRepository dealRepository,
            TaskRepository taskRepository,
            TenantRepository tenantRepository,
            UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.leadRepository = leadRepository;
        this.dealRepository = dealRepository;
        this.taskRepository = taskRepository;
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
    }

    private Long getRequiredTenantId() {
        Long tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new UnauthorizedException("No authenticated tenant context");
        }
        return tenantId;
    }

    private Tenant getRequiredTenant(Long tenantId) {
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
    }

    // ================= CUSTOMERS =================

    @Transactional(readOnly = true)
    public List<CustomerResponse> listCustomers() {
        Long tenantId = getRequiredTenantId();
        return customerRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapCustomerToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        Long tenantId = getRequiredTenantId();
        Customer customer = customerRepository.findByIdAndTenant_Id(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return mapCustomerToResponse(customer);
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = getRequiredTenant(tenantId);

        Customer customer = new Customer();
        customer.setTenant(tenant);
        applyCustomerFields(customer, request);

        Customer saved = customerRepository.save(customer);
        return mapCustomerToResponse(saved);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long customerId, CustomerRequest request) {
        Long tenantId = getRequiredTenantId();
        Customer customer = customerRepository.findByIdAndTenant_Id(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        applyCustomerFields(customer, request);
        Customer updated = customerRepository.save(customer);
        return mapCustomerToResponse(updated);
    }

    @Transactional
    public void deleteCustomer(Long customerId) {
        Long tenantId = getRequiredTenantId();
        Customer customer = customerRepository.findByIdAndTenant_Id(customerId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customerRepository.delete(customer);
    }

    private void applyCustomerFields(Customer c, CustomerRequest req) {
        if (req.getName() != null) c.setName(req.getName().trim());
        if (req.getPhone() != null) c.setPhone(req.getPhone().trim());
        if (req.getEmail() != null) c.setEmail(req.getEmail().trim());
        if (req.getCompany() != null) c.setCompany(req.getCompany().trim());
        if (req.getGstin() != null) c.setGstin(req.getGstin().trim());
        if (req.getCustomerType() != null) c.setCustomerType(req.getCustomerType());
        if (req.getSource() != null) c.setSource(req.getSource());
        if (req.getStatus() != null) c.setStatus(req.getStatus());
        if (req.getAddress() != null) c.setAddress(req.getAddress());
        if (req.getCity() != null) c.setCity(req.getCity());
        if (req.getState() != null) c.setState(req.getState());
        if (req.getPincode() != null) c.setPincode(req.getPincode());
        if (req.getNotes() != null) c.setNotes(req.getNotes());
        if (req.getTags() != null) c.setTags(req.getTags());
    }

    // ================= LEADS =================

    @Transactional(readOnly = true)
    public List<LeadResponse> listLeads() {
        Long tenantId = getRequiredTenantId();
        return leadRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapLeadToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LeadResponse getLead(Long leadId) {
        Long tenantId = getRequiredTenantId();
        Lead lead = leadRepository.findByIdAndTenant_Id(leadId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
        return mapLeadToResponse(lead);
    }

    @Transactional
    public LeadResponse createLead(LeadRequest request) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = getRequiredTenant(tenantId);

        Lead lead = new Lead();
        lead.setTenant(tenant);
        applyLeadFields(lead, request, tenantId);

        Lead saved = leadRepository.save(lead);
        return mapLeadToResponse(saved);
    }

    @Transactional
    public LeadResponse updateLead(Long leadId, LeadRequest request) {
        Long tenantId = getRequiredTenantId();
        Lead lead = leadRepository.findByIdAndTenant_Id(leadId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));

        applyLeadFields(lead, request, tenantId);
        Lead updated = leadRepository.save(lead);
        return mapLeadToResponse(updated);
    }

    @Transactional
    public void deleteLead(Long leadId) {
        Long tenantId = getRequiredTenantId();
        Lead lead = leadRepository.findByIdAndTenant_Id(leadId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found"));
        leadRepository.delete(lead);
    }

    private void applyLeadFields(Lead lead, LeadRequest req, Long tenantId) {
        if (req.getTitle() != null) lead.setTitle(req.getTitle().trim());
        if (req.getContactName() != null) lead.setContactName(req.getContactName().trim());
        if (req.getPhone() != null) lead.setPhone(req.getPhone().trim());
        if (req.getEmail() != null) lead.setEmail(req.getEmail().trim());
        if (req.getSource() != null) lead.setSource(req.getSource());
        if (req.getStatus() != null) lead.setStatus(req.getStatus());
        if (req.getPriority() != null) lead.setPriority(req.getPriority());
        if (req.getEstimatedValue() != null) lead.setEstimatedValue(req.getEstimatedValue());
        if (req.getNextFollowupAt() != null) lead.setNextFollowupAt(req.getNextFollowupAt());
        if (req.getNotes() != null) lead.setNotes(req.getNotes());

        if (req.getCustomerId() != null) {
            customerRepository.findByIdAndTenant_Id(req.getCustomerId(), tenantId)
                    .ifPresent(lead::setCustomer);
        }

        if (req.getAssignedUserId() != null) {
            userRepository.findByIdAndTenant_Id(req.getAssignedUserId(), tenantId)
                    .ifPresent(lead::setAssignedUser);
        }
    }

    // ================= DEALS =================

    @Transactional(readOnly = true)
    public List<DealResponse> listDeals() {
        Long tenantId = getRequiredTenantId();
        return dealRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapDealToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public DealResponse createDeal(DealRequest request) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = getRequiredTenant(tenantId);

        Deal deal = new Deal();
        deal.setTenant(tenant);
        deal.setTitle(request.getTitle().trim());
        deal.setValue(request.getValue());
        if (request.getStage() != null) deal.setStage(request.getStage());
        deal.setExpectedCloseDate(request.getExpectedCloseDate());
        deal.setNotes(request.getNotes());

        if (request.getCustomerId() != null) {
            customerRepository.findByIdAndTenant_Id(request.getCustomerId(), tenantId)
                    .ifPresent(deal::setCustomer);
        }
        if (request.getLeadId() != null) {
            leadRepository.findByIdAndTenant_Id(request.getLeadId(), tenantId)
                    .ifPresent(deal::setLead);
        }
        if (request.getAssignedUserId() != null) {
            userRepository.findByIdAndTenant_Id(request.getAssignedUserId(), tenantId)
                    .ifPresent(deal::setAssignedUser);
        }

        Deal saved = dealRepository.save(deal);
        return mapDealToResponse(saved);
    }

    // ================= TASKS =================

    @Transactional(readOnly = true)
    public List<TaskResponse> listTasks() {
        Long tenantId = getRequiredTenantId();
        return taskRepository.findByTenant_Id(tenantId)
                .stream()
                .map(this::mapTaskToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        Long tenantId = getRequiredTenantId();
        Tenant tenant = getRequiredTenant(tenantId);

        Task task = new Task();
        task.setTenant(tenant);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        task.setRelatedType(request.getRelatedType());
        task.setRelatedId(request.getRelatedId());

        if (request.getAssignedUserId() != null) {
            userRepository.findByIdAndTenant_Id(request.getAssignedUserId(), tenantId)
                    .ifPresent(task::setAssignedUser);
        }

        Task saved = taskRepository.save(task);
        return mapTaskToResponse(saved);
    }

    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, String status) {
        Long tenantId = getRequiredTenantId();
        Task task = taskRepository.findByIdAndTenant_Id(taskId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        task.setStatus(status);
        Task updated = taskRepository.save(task);
        return mapTaskToResponse(updated);
    }

    // ================= ANALYTICS =================

    @Transactional(readOnly = true)
    public CrmAnalyticsResponse getCrmAnalytics() {
        Long tenantId = getRequiredTenantId();
        CrmAnalyticsResponse resp = new CrmAnalyticsResponse();
        resp.setTotalCustomers(customerRepository.countByTenant_Id(tenantId));
        resp.setTotalLeads(leadRepository.countByTenant_Id(tenantId));
        resp.setNewLeads(leadRepository.countByTenant_IdAndStatus(tenantId, "NEW"));
        resp.setWonLeads(leadRepository.countByTenant_IdAndStatus(tenantId, "WON"));
        resp.setTotalDeals(dealRepository.countByTenant_Id(tenantId));

        BigDecimal totalValue = dealRepository.findByTenant_Id(tenantId)
                .stream()
                .map(Deal::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        resp.setTotalDealValue(totalValue);

        resp.setPendingTasks(taskRepository.countByTenant_IdAndStatus(tenantId, "PENDING"));
        resp.setCompletedTasks(taskRepository.countByTenant_IdAndStatus(tenantId, "COMPLETED"));

        return resp;
    }

    // ================= MAPPERS =================

    private CustomerResponse mapCustomerToResponse(Customer c) {
        CustomerResponse r = new CustomerResponse();
        r.setId(c.getId());
        r.setTenantId(c.getTenant().getId());
        r.setName(c.getName());
        r.setPhone(c.getPhone());
        r.setEmail(c.getEmail());
        r.setCompany(c.getCompany());
        r.setGstin(c.getGstin());
        r.setCustomerType(c.getCustomerType());
        r.setSource(c.getSource());
        r.setStatus(c.getStatus());
        r.setAddress(c.getAddress());
        r.setCity(c.getCity());
        r.setState(c.getState());
        r.setPincode(c.getPincode());
        r.setNotes(c.getNotes());
        r.setTags(c.getTags());
        r.setCreatedAt(c.getCreatedAt());
        r.setUpdatedAt(c.getUpdatedAt());
        return r;
    }

    private LeadResponse mapLeadToResponse(Lead l) {
        LeadResponse r = new LeadResponse();
        r.setId(l.getId());
        r.setTenantId(l.getTenant().getId());
        if (l.getCustomer() != null) {
            r.setCustomerId(l.getCustomer().getId());
            r.setCustomerName(l.getCustomer().getName());
        }
        r.setTitle(l.getTitle());
        r.setContactName(l.getContactName());
        r.setPhone(l.getPhone());
        r.setEmail(l.getEmail());
        r.setSource(l.getSource());
        r.setStatus(l.getStatus());
        r.setPriority(l.getPriority());
        r.setEstimatedValue(l.getEstimatedValue());
        if (l.getAssignedUser() != null) {
            r.setAssignedUserId(l.getAssignedUser().getId());
            r.setAssignedUserName(l.getAssignedUser().getFirstName() + " " + (l.getAssignedUser().getLastName() != null ? l.getAssignedUser().getLastName() : ""));
        }
        r.setNextFollowupAt(l.getNextFollowupAt());
        r.setNotes(l.getNotes());
        r.setCreatedAt(l.getCreatedAt());
        r.setUpdatedAt(l.getUpdatedAt());
        return r;
    }

    private DealResponse mapDealToResponse(Deal d) {
        DealResponse r = new DealResponse();
        r.setId(d.getId());
        r.setTenantId(d.getTenant().getId());
        if (d.getCustomer() != null) {
            r.setCustomerId(d.getCustomer().getId());
            r.setCustomerName(d.getCustomer().getName());
        }
        if (d.getLead() != null) {
            r.setLeadId(d.getLead().getId());
        }
        r.setTitle(d.getTitle());
        r.setValue(d.getValue());
        r.setStage(d.getStage());
        r.setExpectedCloseDate(d.getExpectedCloseDate());
        if (d.getAssignedUser() != null) {
            r.setAssignedUserId(d.getAssignedUser().getId());
            r.setAssignedUserName(d.getAssignedUser().getFirstName());
        }
        r.setNotes(d.getNotes());
        r.setCreatedAt(d.getCreatedAt());
        r.setUpdatedAt(d.getUpdatedAt());
        return r;
    }

    private TaskResponse mapTaskToResponse(Task t) {
        TaskResponse r = new TaskResponse();
        r.setId(t.getId());
        r.setTenantId(t.getTenant().getId());
        r.setTitle(t.getTitle());
        r.setDescription(t.getDescription());
        r.setPriority(t.getPriority());
        r.setStatus(t.getStatus());
        r.setDueDate(t.getDueDate());
        if (t.getAssignedUser() != null) {
            r.setAssignedUserId(t.getAssignedUser().getId());
            r.setAssignedUserName(t.getAssignedUser().getFirstName());
        }
        r.setRelatedType(t.getRelatedType());
        r.setRelatedId(t.getRelatedId());
        r.setCreatedAt(t.getCreatedAt());
        r.setUpdatedAt(t.getUpdatedAt());
        return r;
    }
}
