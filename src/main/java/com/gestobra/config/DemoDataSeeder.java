package com.gestobra.config;

import com.gestobra.roles.entity.Permission;
import com.gestobra.roles.entity.PermissionAction;
import com.gestobra.roles.entity.Role;
import com.gestobra.roles.entity.RoleName;
import com.gestobra.roles.repository.PermissionRepository;
import com.gestobra.roles.repository.RoleRepository;
import com.gestobra.users.entity.User;
import com.gestobra.users.entity.UserStatus;
import com.gestobra.users.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@Profile({"dev", "demo"})
@Order(10)
public class DemoDataSeeder implements CommandLineRunner {

    private static final String DEMO_PASSWORD = "Demo1234!";

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(RoleRepository roleRepository,
                          PermissionRepository permissionRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, Permission> permissions = seedPermissions();
        Map<RoleName, Role> roles = seedRoles(permissions);
        seedUser("Ana", "Torres", "admin@gestobra.demo", roles.get(RoleName.ADMIN));
        seedUser("Miguel", "Herrera", "manager@gestobra.demo", roles.get(RoleName.MANAGER));
        seedUser("Carla", "Medina", "supervisor@gestobra.demo", roles.get(RoleName.SUPERVISOR));
        seedUser("Luis", "Vargas", "warehouse@gestobra.demo", roles.get(RoleName.WAREHOUSE_MANAGER));
        seedUser("Cliente", "Demo", "client@gestobra.demo", roles.get(RoleName.CLIENT));
    }

    private Map<String, Permission> seedPermissions() {
        List<PermissionSeed> seeds = List.of(
                new PermissionSeed("USER_READ", "Users", PermissionAction.READ, "Read users"),
                new PermissionSeed("USER_CREATE", "Users", PermissionAction.CREATE, "Create users"),
                new PermissionSeed("USER_UPDATE", "Users", PermissionAction.UPDATE, "Update users"),
                new PermissionSeed("ROLE_READ", "Roles", PermissionAction.READ, "Read roles"),
                new PermissionSeed("ROLE_MANAGE", "Roles", PermissionAction.MANAGE, "Manage role permissions"),
                new PermissionSeed("CLIENT_READ", "Clients", PermissionAction.READ, "Read clients"),
                new PermissionSeed("CLIENT_CREATE", "Clients", PermissionAction.CREATE, "Create clients"),
                new PermissionSeed("CLIENT_UPDATE", "Clients", PermissionAction.UPDATE, "Update clients"),
                new PermissionSeed("PROJECT_READ", "Projects", PermissionAction.READ, "Read projects"),
                new PermissionSeed("PROJECT_CREATE", "Projects", PermissionAction.CREATE, "Create projects"),
                new PermissionSeed("PROJECT_UPDATE", "Projects", PermissionAction.UPDATE, "Update projects"),
                new PermissionSeed("WORKER_READ", "Workers", PermissionAction.READ, "Read workers"),
                new PermissionSeed("WORKER_CREATE", "Workers", PermissionAction.CREATE, "Create workers"),
                new PermissionSeed("WORKER_UPDATE", "Workers", PermissionAction.UPDATE, "Update workers"),
                new PermissionSeed("PROJECT_WORKER_READ", "Project Workers", PermissionAction.READ, "Read project worker assignments"),
                new PermissionSeed("PROJECT_WORKER_CREATE", "Project Workers", PermissionAction.CREATE, "Create project worker assignments"),
                new PermissionSeed("PROJECT_WORKER_UPDATE", "Project Workers", PermissionAction.UPDATE, "Update project worker assignments"),
                new PermissionSeed("MATERIAL_READ", "Materials", PermissionAction.READ, "Read materials"),
                new PermissionSeed("MATERIAL_CREATE", "Materials", PermissionAction.CREATE, "Create materials"),
                new PermissionSeed("MATERIAL_UPDATE", "Materials", PermissionAction.UPDATE, "Update materials"),
                new PermissionSeed("INVENTORY_READ", "Inventory", PermissionAction.READ, "Read inventory"),
                new PermissionSeed("INVENTORY_CREATE", "Inventory", PermissionAction.CREATE, "Create inventory movements"),
                new PermissionSeed("SUPPLIER_READ", "Suppliers", PermissionAction.READ, "Read suppliers"),
                new PermissionSeed("SUPPLIER_CREATE", "Suppliers", PermissionAction.CREATE, "Create suppliers"),
                new PermissionSeed("SUPPLIER_UPDATE", "Suppliers", PermissionAction.UPDATE, "Update suppliers"),
                new PermissionSeed("PURCHASE_READ", "Purchases", PermissionAction.READ, "Read purchases"),
                new PermissionSeed("PURCHASE_CREATE", "Purchases", PermissionAction.CREATE, "Create purchases"),
                new PermissionSeed("PURCHASE_UPDATE", "Purchases", PermissionAction.UPDATE, "Update purchases"),
                new PermissionSeed("PROGRESS_READ", "Progress", PermissionAction.READ, "Read progress reports"),
                new PermissionSeed("PROGRESS_CREATE", "Progress", PermissionAction.CREATE, "Create progress reports"),
                new PermissionSeed("PROGRESS_UPDATE", "Progress", PermissionAction.UPDATE, "Update progress reports"),
                new PermissionSeed("EVIDENCE_READ", "Progress Evidences", PermissionAction.READ, "Read progress evidences"),
                new PermissionSeed("EVIDENCE_CREATE", "Progress Evidences", PermissionAction.CREATE, "Upload progress evidences"),
                new PermissionSeed("EVIDENCE_UPDATE", "Progress Evidences", PermissionAction.UPDATE, "Manage progress evidences"),
                new PermissionSeed("TASK_READ", "Tasks", PermissionAction.READ, "Read tasks"),
                new PermissionSeed("TASK_CREATE", "Tasks", PermissionAction.CREATE, "Create tasks"),
                new PermissionSeed("TASK_UPDATE", "Tasks", PermissionAction.UPDATE, "Update tasks"),
                new PermissionSeed("DAILY_LOG_READ", "Daily Logs", PermissionAction.READ, "Read daily logs"),
                new PermissionSeed("DAILY_LOG_CREATE", "Daily Logs", PermissionAction.CREATE, "Create daily logs"),
                new PermissionSeed("DAILY_LOG_UPDATE", "Daily Logs", PermissionAction.UPDATE, "Update daily logs"),
                new PermissionSeed("COST_READ", "Costs", PermissionAction.READ, "Read project costs"),
                new PermissionSeed("COST_CREATE", "Costs", PermissionAction.CREATE, "Create project expenses"),
                new PermissionSeed("COST_UPDATE", "Costs", PermissionAction.UPDATE, "Update project expenses"),
                new PermissionSeed("DASHBOARD_READ", "Dashboard", PermissionAction.READ, "Read dashboard metrics"),
                new PermissionSeed("REPORT_READ", "Reports", PermissionAction.READ, "Read reports"),
                new PermissionSeed("REPORT_EXPORT", "Reports", PermissionAction.EXPORT, "Export reports")
        );

        Map<String, Permission> permissions = new HashMap<>();
        for (PermissionSeed seed : seeds) {
            Permission permission = permissionRepository.findByCode(seed.code())
                    .orElseGet(() -> {
                        Permission created = new Permission();
                        created.setCode(seed.code());
                        created.setModule(seed.module());
                        created.setAction(seed.action());
                        created.setDescription(seed.description());
                        return permissionRepository.save(created);
                    });
            permissions.put(permission.getCode(), permission);
        }
        return permissions;
    }

    private Map<RoleName, Role> seedRoles(Map<String, Permission> permissions) {
        Map<RoleName, Set<String>> rolePermissions = Map.of(
                RoleName.ADMIN, permissions.keySet(),
                RoleName.MANAGER, Set.of(
                        "USER_READ", "ROLE_READ", "CLIENT_READ", "CLIENT_CREATE", "CLIENT_UPDATE",
                        "PROJECT_READ", "PROJECT_CREATE", "PROJECT_UPDATE",
                        "WORKER_READ", "WORKER_CREATE", "WORKER_UPDATE",
                        "PROJECT_WORKER_READ", "PROJECT_WORKER_CREATE", "PROJECT_WORKER_UPDATE",
                        "MATERIAL_READ", "INVENTORY_READ",
                        "SUPPLIER_READ", "SUPPLIER_CREATE", "SUPPLIER_UPDATE",
                        "PURCHASE_READ", "PURCHASE_CREATE", "PURCHASE_UPDATE",
                        "PROGRESS_READ", "PROGRESS_UPDATE", "EVIDENCE_READ", "EVIDENCE_UPDATE",
                        "TASK_READ", "TASK_CREATE", "TASK_UPDATE",
                        "DAILY_LOG_READ",
                        "COST_READ", "COST_CREATE", "COST_UPDATE",
                        "DASHBOARD_READ", "REPORT_READ", "REPORT_EXPORT"
                ),
                RoleName.SUPERVISOR, Set.of(
                        "CLIENT_READ", "PROJECT_READ", "WORKER_READ", "PROJECT_WORKER_READ",
                        "MATERIAL_READ", "INVENTORY_READ", "INVENTORY_CREATE",
                        "PROGRESS_READ", "PROGRESS_CREATE", "PROGRESS_UPDATE",
                        "EVIDENCE_READ", "EVIDENCE_CREATE", "EVIDENCE_UPDATE",
                        "TASK_READ", "TASK_CREATE", "TASK_UPDATE",
                        "DAILY_LOG_READ", "DAILY_LOG_CREATE", "DAILY_LOG_UPDATE",
                        "DASHBOARD_READ", "REPORT_READ"
                ),
                RoleName.WAREHOUSE_MANAGER, Set.of(
                        "PROJECT_READ",
                        "MATERIAL_READ", "MATERIAL_CREATE", "MATERIAL_UPDATE",
                        "INVENTORY_READ", "INVENTORY_CREATE",
                        "SUPPLIER_READ", "SUPPLIER_CREATE", "SUPPLIER_UPDATE",
                        "PURCHASE_READ", "PURCHASE_CREATE", "PURCHASE_UPDATE",
                        "TASK_READ", "DAILY_LOG_READ",
                        "DASHBOARD_READ", "REPORT_READ"
                ),
                RoleName.CLIENT, Set.of("PROJECT_READ", "REPORT_READ")
        );

        Map<RoleName, Role> roles = new EnumMap<>(RoleName.class);
        for (RoleName roleName : RoleName.values()) {
            Role role = roleRepository.findByName(roleName)
                    .orElseGet(() -> {
                        Role created = new Role();
                        created.setName(roleName);
                        created.setDescription(descriptionFor(roleName));
                        return created;
                    });
            role.setPermissions(resolvePermissions(rolePermissions.getOrDefault(roleName, Set.of()), permissions));
            roles.put(roleName, roleRepository.save(role));
        }
        return roles;
    }

    private void seedUser(String firstName, String lastName, String email, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhone(null);
        user.setStatus(UserStatus.ACTIVE);
        user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
        user.setRoles(Set.of(role));
        userRepository.save(user);
    }

    private Set<Permission> resolvePermissions(Set<String> codes, Map<String, Permission> permissions) {
        Set<Permission> resolved = new HashSet<>();
        for (String code : codes) {
            Permission permission = permissions.get(code);
            if (permission != null) {
                resolved.add(permission);
            }
        }
        return resolved;
    }

    private String descriptionFor(RoleName roleName) {
        return switch (roleName) {
            case ADMIN -> "Full access to GestObra administration";
            case MANAGER -> "Project, cost, dashboard and report management";
            case SUPERVISOR -> "Site progress, tasks and daily log operations";
            case WAREHOUSE_MANAGER -> "Materials and inventory operations";
            case CLIENT -> "Read-only client access prepared for future phases";
        };
    }

    private record PermissionSeed(String code, String module, PermissionAction action, String description) {
    }
}
