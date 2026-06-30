package com.gestobra.config;

import com.gestobra.clients.entity.Client;
import com.gestobra.clients.enums.ClientStatus;
import com.gestobra.clients.repository.ClientRepository;
import com.gestobra.costs.entity.ProjectExpense;
import com.gestobra.costs.enums.ExpenseCategory;
import com.gestobra.costs.repository.ProjectExpenseRepository;
import com.gestobra.dailylogs.entity.DailyLog;
import com.gestobra.dailylogs.enums.WeatherType;
import com.gestobra.dailylogs.repository.DailyLogRepository;
import com.gestobra.inventory.entity.InventoryMovement;
import com.gestobra.inventory.enums.InventoryMovementType;
import com.gestobra.inventory.repository.InventoryMovementRepository;
import com.gestobra.materials.entity.Material;
import com.gestobra.materials.enums.MaterialStatus;
import com.gestobra.materials.enums.MaterialUnit;
import com.gestobra.materials.repository.MaterialRepository;
import com.gestobra.progress.entity.ProgressReport;
import com.gestobra.progress.enums.ProgressReportStatus;
import com.gestobra.progress.repository.ProgressReportRepository;
import com.gestobra.projects.entity.Project;
import com.gestobra.projects.enums.ProjectPriority;
import com.gestobra.projects.enums.ProjectStatus;
import com.gestobra.projects.repository.ProjectRepository;
import com.gestobra.projectworkers.entity.ProjectWorker;
import com.gestobra.projectworkers.enums.AssignmentStatus;
import com.gestobra.projectworkers.repository.ProjectWorkerRepository;
import com.gestobra.purchases.entity.Purchase;
import com.gestobra.purchases.entity.PurchaseItem;
import com.gestobra.purchases.enums.PurchaseStatus;
import com.gestobra.purchases.repository.PurchaseRepository;
import com.gestobra.suppliers.entity.Supplier;
import com.gestobra.suppliers.enums.SupplierStatus;
import com.gestobra.suppliers.repository.SupplierRepository;
import com.gestobra.tasks.entity.Task;
import com.gestobra.tasks.enums.TaskPriority;
import com.gestobra.tasks.enums.TaskStatus;
import com.gestobra.tasks.repository.TaskRepository;
import com.gestobra.users.entity.User;
import com.gestobra.users.repository.UserRepository;
import com.gestobra.workers.entity.Worker;
import com.gestobra.workers.enums.WorkerStatus;
import com.gestobra.workers.enums.WorkerTrade;
import com.gestobra.workers.repository.WorkerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Profile("local")
@Order(20)
public class LocalDemoDataSeeder implements CommandLineRunner {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.18");

    private final ClientRepository clientRepository;
    private final ProjectRepository projectRepository;
    private final WorkerRepository workerRepository;
    private final ProjectWorkerRepository projectWorkerRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final PurchaseRepository purchaseRepository;
    private final InventoryMovementRepository inventoryMovementRepository;
    private final ProgressReportRepository progressReportRepository;
    private final TaskRepository taskRepository;
    private final DailyLogRepository dailyLogRepository;
    private final ProjectExpenseRepository projectExpenseRepository;
    private final UserRepository userRepository;

    public LocalDemoDataSeeder(ClientRepository clientRepository,
                               ProjectRepository projectRepository,
                               WorkerRepository workerRepository,
                               ProjectWorkerRepository projectWorkerRepository,
                               MaterialRepository materialRepository,
                               SupplierRepository supplierRepository,
                               PurchaseRepository purchaseRepository,
                               InventoryMovementRepository inventoryMovementRepository,
                               ProgressReportRepository progressReportRepository,
                               TaskRepository taskRepository,
                               DailyLogRepository dailyLogRepository,
                               ProjectExpenseRepository projectExpenseRepository,
                               UserRepository userRepository) {
        this.clientRepository = clientRepository;
        this.projectRepository = projectRepository;
        this.workerRepository = workerRepository;
        this.projectWorkerRepository = projectWorkerRepository;
        this.materialRepository = materialRepository;
        this.supplierRepository = supplierRepository;
        this.purchaseRepository = purchaseRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.progressReportRepository = progressReportRepository;
        this.taskRepository = taskRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.projectExpenseRepository = projectExpenseRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();
        User admin = user("admin@gestobra.demo");
        User manager = user("manager@gestobra.demo");
        User supervisor = user("supervisor@gestobra.demo");
        User warehouse = user("warehouse@gestobra.demo");

        Map<String, Client> clients = seedClients();
        Map<String, Project> projects = seedProjects(today, clients, manager, supervisor);
        Map<String, Worker> workers = seedWorkers();
        Map<String, Material> materials = seedMaterials();
        Map<String, Supplier> suppliers = seedSuppliers();

        seedProjectWorkers(today, projects, workers);
        Map<String, Purchase> purchases = seedPurchases(today, projects, materials, suppliers, manager, warehouse);
        seedInventory(today, projects, materials, purchases, warehouse);
        seedProgress(today, projects, supervisor);
        seedTasks(today, projects, manager, supervisor, warehouse);
        seedDailyLogs(today, projects, supervisor);
        seedExpenses(today, projects, admin, manager);
    }

    private Map<String, Client> seedClients() {
        Map<String, Client> clients = new LinkedHashMap<>();
        clients.put("andes", client("Inmobiliaria Andes SAC", "20604578123", "contacto@andes.demo", "987 420 115",
                "Av. Javier Prado 1840, San Isidro", "Rosa Caceres"));
        clients.put("municipalidad", client("Municipalidad Distrital de Barranco", "20131368152", "obras@barranco.demo", "01 247 1120",
                "Av. San Martin 150, Barranco", "Carlos Rivas"));
        clients.put("nova", client("Grupo Comercial Nova", "20556788991", "proyectos@nova.demo", "956 778 310",
                "Calle Los Alamos 320, Surco", "Patricia Leon"));
        clients.put("familia", client("Familia Salazar Quiroz", "10458796321", "familia.salazar@demo.demo", "999 184 220",
                "Jr. Los Cedros 451, San Borja", "Mariana Salazar"));
        return clients;
    }

    private Map<String, Project> seedProjects(LocalDate today,
                                              Map<String, Client> clients,
                                              User manager,
                                              User supervisor) {
        Map<String, Project> projects = new LinkedHashMap<>();
        projects.put("oficinas", project("GO-2026-001", "Remodelacion Oficinas Miraflores",
                "Adecuacion integral de oficinas administrativas y salas de reunion.",
                "Miraflores, Lima", clients.get("andes"), manager,
                today.minusDays(62), today.plusDays(38), "180000.00", 62,
                ProjectStatus.IN_PROGRESS, ProjectPriority.HIGH));
        projects.put("vivienda", project("GO-2026-002", "Ampliacion Vivienda San Borja",
                "Segundo nivel, escalera interior y acabados en vivienda familiar.",
                "San Borja, Lima", clients.get("familia"), supervisor,
                today.minusDays(28), today.plusDays(62), "95000.00", 35,
                ProjectStatus.IN_PROGRESS, ProjectPriority.MEDIUM));
        projects.put("fachada", project("GO-2026-003", "Mantenimiento Fachada San Miguel",
                "Reparacion de fisuras, pintura exterior y cambio de canaletas.",
                "San Miguel, Lima", clients.get("nova"), supervisor,
                today.minusDays(54), today.minusDays(5), "48000.00", 78,
                ProjectStatus.IN_PROGRESS, ProjectPriority.CRITICAL));
        projects.put("centro", project("GO-2026-004", "Mejoramiento Centro Comunal Barranco",
                "Rehabilitacion de ambientes multiuso y accesos peatonales.",
                "Barranco, Lima", clients.get("municipalidad"), manager,
                today.plusDays(8), today.plusDays(96), "125000.00", 0,
                ProjectStatus.PLANNED, ProjectPriority.HIGH));
        projects.put("local", project("GO-2026-005", "Local Comercial Alameda",
                "Implementacion de falso cielo, iluminacion y acabados de tienda.",
                "Surco, Lima", clients.get("nova"), manager,
                today.minusDays(92), today.minusDays(8), "72000.00", 100,
                ProjectStatus.COMPLETED, ProjectPriority.MEDIUM));
        return projects;
    }

    private Map<String, Worker> seedWorkers() {
        Map<String, Worker> workers = new LinkedHashMap<>();
        workers.put("julio", worker("Julio", "Quispe", "45871236", "988 112 458", "julio.quispe@worker.demo", WorkerTrade.MASTER_BUILDER, "210.00", WorkerStatus.ASSIGNED));
        workers.put("ernesto", worker("Ernesto", "Mamani", "47209114", "944 630 218", "ernesto.mamani@worker.demo", WorkerTrade.MASON, "165.00", WorkerStatus.ASSIGNED));
        workers.put("rosa", worker("Rosa", "Huaman", "42678192", "955 715 604", "rosa.huaman@worker.demo", WorkerTrade.ELECTRICIAN, "190.00", WorkerStatus.ASSIGNED));
        workers.put("diego", worker("Diego", "Castillo", "70124588", "987 320 440", "diego.castillo@worker.demo", WorkerTrade.PLUMBER, "175.00", WorkerStatus.ASSIGNED));
        workers.put("marco", worker("Marco", "Torres", "46900231", "961 402 889", "marco.torres@worker.demo", WorkerTrade.PAINTER, "155.00", WorkerStatus.ASSIGNED));
        workers.put("elena", worker("Elena", "Paredes", "43099812", "943 115 779", "elena.paredes@worker.demo", WorkerTrade.CARPENTER, "180.00", WorkerStatus.AVAILABLE));
        workers.put("oscar", worker("Oscar", "Rojas", "71200845", "999 331 120", "oscar.rojas@worker.demo", WorkerTrade.WELDER, "185.00", WorkerStatus.AVAILABLE));
        workers.put("luis", worker("Luis", "Aguirre", "48122390", "923 188 771", "luis.aguirre@worker.demo", WorkerTrade.HELPER, "115.00", WorkerStatus.ASSIGNED));
        workers.put("karla", worker("Karla", "Nunez", "44780125", "976 222 540", "karla.nunez@worker.demo", WorkerTrade.SUPERVISOR, "240.00", WorkerStatus.ASSIGNED));
        workers.put("pedro", worker("Pedro", "Vega", "43218774", "934 501 337", "pedro.vega@worker.demo", WorkerTrade.OTHER, "135.00", WorkerStatus.INACTIVE));
        return workers;
    }

    private Map<String, Material> seedMaterials() {
        Map<String, Material> materials = new LinkedHashMap<>();
        materials.put("cemento", material("MAT-CEM-001", "Cemento Portland Tipo I", "Bolsas de 42.5 kg", "Cemento", MaterialUnit.BAG, "50.000", "30.000", "31.50"));
        materials.put("fierro", material("MAT-FIE-038", "Fierro corrugado 3/8", "Varilla de 9 metros", "Acero", MaterialUnit.UNIT, "120.000", "50.000", "22.80"));
        materials.put("ladrillo", material("MAT-LAD-KK18", "Ladrillo King Kong 18 huecos", "Unidad ceramica para muros", "Albanileria", MaterialUnit.UNIT, "450.000", "500.000", "1.25"));
        materials.put("arena", material("MAT-ARE-FINA", "Arena fina lavada", "Agregado para tarrajeo", "Agregados", MaterialUnit.M3, "18.000", "10.000", "68.00"));
        materials.put("pintura", material("MAT-PIN-LTX", "Pintura latex lavable blanco", "Balde de 4 galones", "Acabados", MaterialUnit.GALLON, "0.000", "8.000", "46.00"));
        materials.put("cable", material("MAT-CAB-12AWG", "Cable THW 12 AWG", "Rollo para instalaciones electricas", "Electricidad", MaterialUnit.M, "12.000", "30.000", "3.90"));
        materials.put("tuberia", material("MAT-PVC-1-2", "Tuberia PVC SAP 1/2", "Tubo de 3 metros", "Sanitarias", MaterialUnit.UNIT, "80.000", "40.000", "8.50"));
        materials.put("drywall", material("MAT-DRY-ST", "Plancha drywall ST 1/2", "Plancha 1.22 x 2.44 m", "Drywall", MaterialUnit.UNIT, "35.000", "20.000", "38.00"));
        return materials;
    }

    private Map<String, Supplier> seedSuppliers() {
        Map<String, Supplier> suppliers = new LinkedHashMap<>();
        suppliers.put("ferrepro", supplier("FerrePro Lima SAC", "20601122334", "ventas@ferrepro.demo", "01 612 4400", "Av. Argentina 2150, Lima", "Hector Prado"));
        suppliers.put("construmax", supplier("Construmax Distribuciones", "20509887112", "pedidos@construmax.demo", "01 445 9820", "Av. Industrial 560, Ate", "Natalia Herrera"));
        suppliers.put("electro", supplier("ElectroRed Peru", "20451299871", "comercial@electrored.demo", "01 330 7421", "Av. Canada 1220, La Victoria", "Victor Salas"));
        suppliers.put("acabados", supplier("Acabados del Sur", "20677890031", "cotizaciones@acabadossur.demo", "01 271 6500", "Panamericana Sur km 21, Villa El Salvador", "Milagros Poma"));
        return suppliers;
    }

    private void seedProjectWorkers(LocalDate today, Map<String, Project> projects, Map<String, Worker> workers) {
        projectWorker(projects.get("oficinas"), workers.get("julio"), "Maestro de obra", today.minusDays(58), null, "215.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("oficinas"), workers.get("rosa"), "Instalaciones electricas", today.minusDays(40), null, "195.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("oficinas"), workers.get("luis"), "Ayudante general", today.minusDays(35), null, "120.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("vivienda"), workers.get("ernesto"), "Albanileria", today.minusDays(25), null, "168.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("vivienda"), workers.get("diego"), "Instalaciones sanitarias", today.minusDays(18), null, "178.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("fachada"), workers.get("marco"), "Pintura exterior", today.minusDays(48), null, "160.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("fachada"), workers.get("karla"), "Supervision de seguridad", today.minusDays(52), null, "245.00", AssignmentStatus.ACTIVE);
        projectWorker(projects.get("local"), workers.get("elena"), "Carpinteria y mobiliario", today.minusDays(84), today.minusDays(10), "182.00", AssignmentStatus.FINISHED);
    }

    private Map<String, Purchase> seedPurchases(LocalDate today,
                                                Map<String, Project> projects,
                                                Map<String, Material> materials,
                                                Map<String, Supplier> suppliers,
                                                User manager,
                                                User warehouse) {
        Map<String, Purchase> purchases = new LinkedHashMap<>();
        purchases.put("oc101", purchase("OC-2026-0101", today.minusDays(25), suppliers.get("ferrepro"), projects.get("oficinas"), PurchaseStatus.RECEIVED, manager, warehouse,
                "Compra de materiales estructurales para oficinas.",
                new ItemSeed(materials.get("cemento"), "Cemento Portland Tipo I", "120.000", "31.50"),
                new ItemSeed(materials.get("fierro"), "Fierro corrugado 3/8", "180.000", "22.80"),
                new ItemSeed(materials.get("ladrillo"), "Ladrillo King Kong 18 huecos", "1800.000", "1.25")));
        purchases.put("oc102", purchase("OC-2026-0102", today.minusDays(16), suppliers.get("electro"), projects.get("oficinas"), PurchaseStatus.RECEIVED, manager, warehouse,
                "Material electrico para tablero y circuitos.",
                new ItemSeed(materials.get("cable"), "Cable THW 12 AWG", "420.000", "3.90"),
                new ItemSeed(materials.get("tuberia"), "Tuberia PVC SAP 1/2", "90.000", "8.50")));
        purchases.put("oc103", purchase("OC-2026-0103", today.minusDays(14), suppliers.get("acabados"), projects.get("fachada"), PurchaseStatus.RECEIVED, manager, warehouse,
                "Acabados y pintura para fachada.",
                new ItemSeed(materials.get("pintura"), "Pintura latex lavable blanco", "24.000", "46.00"),
                new ItemSeed(materials.get("arena"), "Arena fina lavada", "10.000", "68.00")));
        purchases.put("oc104", purchase("OC-2026-0104", today.minusDays(4), suppliers.get("construmax"), projects.get("vivienda"), PurchaseStatus.ORDERED, manager, null,
                "Pedido pendiente para ampliacion de vivienda.",
                new ItemSeed(materials.get("drywall"), "Plancha drywall ST 1/2", "35.000", "38.00"),
                new ItemSeed(materials.get("cemento"), "Cemento Portland Tipo I", "45.000", "31.50")));
        return purchases;
    }

    private void seedInventory(LocalDate today,
                               Map<String, Project> projects,
                               Map<String, Material> materials,
                               Map<String, Purchase> purchases,
                               User warehouse) {
        movement(materials.get("cemento"), null, purchases.get("oc101"), InventoryMovementType.IN, "120.000", "31.50", "Ingreso por OC-2026-0101", today.minusDays(24), warehouse, "0.000", "120.000");
        movement(materials.get("fierro"), null, purchases.get("oc101"), InventoryMovementType.IN, "180.000", "22.80", "Ingreso por OC-2026-0101", today.minusDays(24), warehouse, "0.000", "180.000");
        movement(materials.get("ladrillo"), null, purchases.get("oc101"), InventoryMovementType.IN, "1800.000", "1.25", "Ingreso por OC-2026-0101", today.minusDays(24), warehouse, "0.000", "1800.000");
        movement(materials.get("cable"), null, purchases.get("oc102"), InventoryMovementType.IN, "420.000", "3.90", "Ingreso por OC-2026-0102", today.minusDays(15), warehouse, "0.000", "420.000");
        movement(materials.get("pintura"), null, purchases.get("oc103"), InventoryMovementType.IN, "24.000", "46.00", "Ingreso por OC-2026-0103", today.minusDays(13), warehouse, "0.000", "24.000");
        movement(materials.get("cemento"), projects.get("oficinas"), null, InventoryMovementType.OUT, "70.000", "31.50", "Consumo en tabiqueria y resanes", today.minusDays(12), warehouse, "120.000", "50.000");
        movement(materials.get("fierro"), projects.get("oficinas"), null, InventoryMovementType.OUT, "60.000", "22.80", "Refuerzo de dinteles y vanos", today.minusDays(11), warehouse, "180.000", "120.000");
        movement(materials.get("ladrillo"), projects.get("vivienda"), null, InventoryMovementType.OUT, "1350.000", "1.25", "Levantamiento de muros segundo nivel", today.minusDays(9), warehouse, "1800.000", "450.000");
        movement(materials.get("cable"), projects.get("oficinas"), null, InventoryMovementType.OUT, "408.000", "3.90", "Cableado de puestos y luminarias", today.minusDays(6), warehouse, "420.000", "12.000");
        movement(materials.get("pintura"), projects.get("fachada"), null, InventoryMovementType.OUT, "24.000", "46.00", "Pintura exterior aplicada", today.minusDays(3), warehouse, "24.000", "0.000");
        movement(materials.get("arena"), projects.get("fachada"), null, InventoryMovementType.OUT, "4.000", "68.00", "Preparacion de mortero para resanes", today.minusDays(3), warehouse, "22.000", "18.000");
    }

    private void seedProgress(LocalDate today, Map<String, Project> projects, User supervisor) {
        progress(projects.get("oficinas"), today.minusDays(20), 45, "Demolicion interior, canalizaciones y trazado de tabiqueria terminados.", "Se requiere confirmar entrega de luminarias.", ProgressReportStatus.APPROVED, supervisor);
        progress(projects.get("oficinas"), today.minusDays(5), 62, "Tabiqueria drywall avanzada y cableado principal instalado.", "Cuadrilla electrica continua con pruebas por circuito.", ProgressReportStatus.SUBMITTED, supervisor);
        progress(projects.get("vivienda"), today.minusDays(7), 35, "Muros del segundo nivel al 70% y encofrado de escalera preparado.", "Cliente aprobo cambio de ubicacion de punto sanitario.", ProgressReportStatus.SUBMITTED, supervisor);
        progress(projects.get("fachada"), today.minusDays(4), 78, "Resanes y sellado de fisuras completados; primera mano de pintura aplicada.", "Retraso por lluvias ligeras en dos jornadas.", ProgressReportStatus.SUBMITTED, supervisor);
        progress(projects.get("local"), today.minusDays(9), 100, "Entrega de local comercial con acabados, luminarias y limpieza final.", "Acta de conformidad pendiente de archivo digital.", ProgressReportStatus.APPROVED, supervisor);
    }

    private void seedTasks(LocalDate today,
                           Map<String, Project> projects,
                           User manager,
                           User supervisor,
                           User warehouse) {
        task(projects.get("oficinas"), "Validar tablero electrico principal", "Revisar carga por circuito antes de cierre de cielo raso.", supervisor, TaskPriority.HIGH, TaskStatus.IN_PROGRESS, today.plusDays(2), true, manager);
        task(projects.get("oficinas"), "Comprar luminarias LED", "Pendiente aprobacion de modelo final por cliente.", warehouse, TaskPriority.MEDIUM, TaskStatus.TODO, today.plusDays(5), false, manager);
        task(projects.get("vivienda"), "Vaciar escalera interior", "Coordinar mixer y vibradora para jornada de concreto.", supervisor, TaskPriority.HIGH, TaskStatus.TODO, today.plusDays(3), true, manager);
        task(projects.get("fachada"), "Retirar andamios de fachada lateral", "Programar desmontaje seguro y limpieza de vereda.", supervisor, TaskPriority.CRITICAL, TaskStatus.BLOCKED, today.minusDays(2), true, manager);
        task(projects.get("fachada"), "Reposicion de pintura faltante", "Stock agotado; solicitar compra urgente.", warehouse, TaskPriority.HIGH, TaskStatus.TODO, today.minusDays(1), true, manager);
        task(projects.get("centro"), "Revisar expediente tecnico", "Validar metrados antes de iniciar adquisiciones.", manager, TaskPriority.MEDIUM, TaskStatus.TODO, today.plusDays(7), false, manager);
        task(projects.get("local"), "Archivar acta de conformidad", "Subir acta final firmada al expediente del proyecto.", manager, TaskPriority.LOW, TaskStatus.DONE, today.minusDays(6), false, manager);
    }

    private void seedDailyLogs(LocalDate today, Map<String, Project> projects, User supervisor) {
        dailyLog(projects.get("oficinas"), today.minusDays(3), WeatherType.CLOUDY, "Avance de cableado y cierre parcial de tabiques.", 7,
                "Instalacion de tuberias EMT, pase de cable THW y resane de vanos.",
                "Se detecto diferencia en plano electrico de sala norte.",
                "Cable THW 12 AWG, tuberia PVC, drywall.",
                "Se coordinara revision con proyectista electrico.", supervisor);
        dailyLog(projects.get("vivienda"), today.minusDays(2), WeatherType.SUNNY, "Jornada de albanileria en segundo nivel.", 5,
                "Levantamiento de muros, preparacion de escalera y limpieza de area.",
                "Sin incidentes reportados.",
                "Ladrillo King Kong, cemento, arena fina.",
                "Cliente solicito visita para sabado.", supervisor);
        dailyLog(projects.get("fachada"), today.minusDays(1), WeatherType.RAINY, "Trabajos limitados por lluvia ligera.", 4,
                "Resanes menores en fachada posterior y proteccion de paños pintados.",
                "No se pudo avanzar pintura en zona frontal.",
                "Pintura latex, masilla exterior.",
                "Reprogramar segunda mano cuando mejore clima.", supervisor);
    }

    private void seedExpenses(LocalDate today, Map<String, Project> projects, User admin, User manager) {
        expense(projects.get("oficinas"), ExpenseCategory.TRANSPORT, "Flete de materiales desde proveedor a obra", "850.00", today.minusDays(24), manager);
        expense(projects.get("oficinas"), ExpenseCategory.PERMIT, "Permiso municipal para trabajos nocturnos", "420.00", today.minusDays(18), admin);
        expense(projects.get("vivienda"), ExpenseCategory.EQUIPMENT, "Alquiler de mezcladora por semana", "1250.00", today.minusDays(12), manager);
        expense(projects.get("fachada"), ExpenseCategory.EQUIPMENT, "Alquiler de andamios multidireccionales", "5200.00", today.minusDays(20), manager);
        expense(projects.get("fachada"), ExpenseCategory.SERVICE, "Servicio de limpieza final y eliminacion de desmonte", "1850.00", today.minusDays(2), admin);
        expense(projects.get("local"), ExpenseCategory.ADMINISTRATIVE, "Certificado de conformidad de instalaciones", "620.00", today.minusDays(9), admin);
    }

    private Client client(String name, String document, String email, String phone, String address, String contact) {
        Client client = new Client();
        client.setName(name);
        client.setDocumentNumber(document);
        client.setEmail(email);
        client.setPhone(phone);
        client.setAddress(address);
        client.setContactName(contact);
        client.setStatus(ClientStatus.ACTIVE);
        return clientRepository.save(client);
    }

    private Project project(String code,
                            String name,
                            String description,
                            String location,
                            Client client,
                            User responsible,
                            LocalDate start,
                            LocalDate end,
                            String budget,
                            int progress,
                            ProjectStatus status,
                            ProjectPriority priority) {
        Project project = new Project();
        project.setCode(code);
        project.setName(name);
        project.setDescription(description);
        project.setLocation(location);
        project.setClient(client);
        project.setResponsibleUser(responsible);
        project.setStartDate(start);
        project.setEndDate(end);
        project.setEstimatedBudget(money(budget));
        project.setProgressPercentage(progress);
        project.setStatus(status);
        project.setPriority(priority);
        return projectRepository.save(project);
    }

    private Worker worker(String firstName,
                          String lastName,
                          String document,
                          String phone,
                          String email,
                          WorkerTrade trade,
                          String dailyRate,
                          WorkerStatus status) {
        Worker worker = new Worker();
        worker.setFirstName(firstName);
        worker.setLastName(lastName);
        worker.setDocumentNumber(document);
        worker.setPhone(phone);
        worker.setEmail(email);
        worker.setTrade(trade);
        worker.setDailyRate(money(dailyRate));
        worker.setStatus(status);
        return workerRepository.save(worker);
    }

    private Material material(String sku,
                              String name,
                              String description,
                              String category,
                              MaterialUnit unit,
                              String currentStock,
                              String minimumStock,
                              String referenceCost) {
        Material material = new Material();
        material.setSku(sku);
        material.setName(name);
        material.setDescription(description);
        material.setCategory(category);
        material.setUnit(unit);
        material.setCurrentStock(decimal(currentStock));
        material.setMinimumStock(decimal(minimumStock));
        material.setReferenceCost(money(referenceCost));
        material.setStatus(MaterialStatus.ACTIVE);
        return materialRepository.save(material);
    }

    private Supplier supplier(String name, String document, String email, String phone, String address, String contact) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setDocumentNumber(document);
        supplier.setEmail(email);
        supplier.setPhone(phone);
        supplier.setAddress(address);
        supplier.setContactName(contact);
        supplier.setStatus(SupplierStatus.ACTIVE);
        return supplierRepository.save(supplier);
    }

    private ProjectWorker projectWorker(Project project,
                                        Worker worker,
                                        String role,
                                        LocalDate start,
                                        LocalDate end,
                                        String rate,
                                        AssignmentStatus status) {
        ProjectWorker assignment = new ProjectWorker();
        assignment.setProject(project);
        assignment.setWorker(worker);
        assignment.setRoleOnProject(role);
        assignment.setStartDate(start);
        assignment.setEndDate(end);
        assignment.setAgreedDailyRate(money(rate));
        assignment.setStatus(status);
        return projectWorkerRepository.save(assignment);
    }

    private Purchase purchase(String number,
                              LocalDate date,
                              Supplier supplier,
                              Project project,
                              PurchaseStatus status,
                              User createdBy,
                              User receivedBy,
                              String notes,
                              ItemSeed... items) {
        Purchase purchase = new Purchase();
        purchase.setPurchaseNumber(number);
        purchase.setPurchaseDate(date);
        purchase.setSupplier(supplier);
        purchase.setProject(project);
        purchase.setStatus(status);
        purchase.setCreatedBy(createdBy);
        purchase.setReceivedBy(receivedBy);
        purchase.setReceivedAt(status == PurchaseStatus.RECEIVED ? date.plusDays(1).atTime(10, 30) : null);
        purchase.setNotes(notes);

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemSeed seed : items) {
            PurchaseItem item = new PurchaseItem();
            BigDecimal quantity = decimal(seed.quantity());
            BigDecimal unitCost = money(seed.unitCost());
            BigDecimal total = quantity.multiply(unitCost).setScale(2, RoundingMode.HALF_UP);
            item.setMaterial(seed.material());
            item.setDescription(seed.description());
            item.setQuantity(quantity);
            item.setUnitCost(unitCost);
            item.setTotal(total);
            purchase.addItem(item);
            subtotal = subtotal.add(total);
        }

        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        purchase.setSubtotal(subtotal);
        purchase.setTax(tax);
        purchase.setTotal(subtotal.add(tax));
        return purchaseRepository.save(purchase);
    }

    private InventoryMovement movement(Material material,
                                       Project project,
                                       Purchase purchase,
                                       InventoryMovementType type,
                                       String quantity,
                                       String unitCost,
                                       String reason,
                                       LocalDate date,
                                       User createdBy,
                                       String stockBefore,
                                       String stockAfter) {
        InventoryMovement movement = new InventoryMovement();
        movement.setMaterial(material);
        movement.setProject(project);
        movement.setPurchase(purchase);
        movement.setType(type);
        movement.setQuantity(decimal(quantity));
        movement.setUnitCost(money(unitCost));
        movement.setTotalCost(decimal(quantity).multiply(money(unitCost)).setScale(2, RoundingMode.HALF_UP));
        movement.setReason(reason);
        movement.setMovementDate(date);
        movement.setCreatedBy(createdBy);
        movement.setStockBefore(decimal(stockBefore));
        movement.setStockAfter(decimal(stockAfter));
        return inventoryMovementRepository.save(movement);
    }

    private ProgressReport progress(Project project,
                                    LocalDate date,
                                    int percentage,
                                    String description,
                                    String observations,
                                    ProgressReportStatus status,
                                    User createdBy) {
        ProgressReport report = new ProgressReport();
        report.setProject(project);
        report.setReportDate(date);
        report.setPercentage(percentage);
        report.setDescription(description);
        report.setObservations(observations);
        report.setStatus(status);
        report.setCreatedBy(createdBy);
        return progressReportRepository.save(report);
    }

    private Task task(Project project,
                      String title,
                      String description,
                      User assignedTo,
                      TaskPriority priority,
                      TaskStatus status,
                      LocalDate dueDate,
                      boolean critical,
                      User createdBy) {
        Task task = new Task();
        task.setProject(project);
        task.setTitle(title);
        task.setDescription(description);
        task.setAssignedToUser(assignedTo);
        task.setPriority(priority);
        task.setStatus(status);
        task.setDueDate(dueDate);
        task.setCritical(critical);
        task.setCreatedBy(createdBy);
        if (status == TaskStatus.DONE) {
            task.setCompletedAt(LocalDateTime.now().minusDays(5));
        }
        return taskRepository.save(task);
    }

    private DailyLog dailyLog(Project project,
                              LocalDate date,
                              WeatherType weather,
                              String summary,
                              int workers,
                              String activities,
                              String issues,
                              String materials,
                              String observations,
                              User createdBy) {
        DailyLog log = new DailyLog();
        log.setProject(project);
        log.setLogDate(date);
        log.setWeather(weather);
        log.setSummary(summary);
        log.setWorkerCount(workers);
        log.setActivities(activities);
        log.setIssues(issues);
        log.setMaterialsUsed(materials);
        log.setObservations(observations);
        log.setCreatedBy(createdBy);
        return dailyLogRepository.save(log);
    }

    private ProjectExpense expense(Project project,
                                   ExpenseCategory category,
                                   String description,
                                   String amount,
                                   LocalDate date,
                                   User createdBy) {
        ProjectExpense expense = new ProjectExpense();
        expense.setProject(project);
        expense.setCategory(category);
        expense.setDescription(description);
        expense.setAmount(money(amount));
        expense.setExpenseDate(date);
        expense.setCreatedBy(createdBy);
        expense.setActive(true);
        return projectExpenseRepository.save(expense);
    }

    private User user(String email) {
        return userRepository.findByEmailIgnoreCase(email).orElse(null);
    }

    private BigDecimal money(String value) {
        return new BigDecimal(value).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }

    private record ItemSeed(Material material, String description, String quantity, String unitCost) {
    }
}
