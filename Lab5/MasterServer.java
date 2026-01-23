import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MasterServer - Coordonatorul sistemului de fișiere distribuit
 * 
 * Responsabilități:
 * - Gestionează lista de replici disponibile
 * - Coordonează scrierea și citirea datelor pe/de pe replici
 * - Menține un catalog de fișiere (hash → lista de replici care îl conțin)
 * - Detectează și gestionează replicile căzute (fault tolerance)
 * 
 * Strategia de replicare:
 * - Fiecare fișier este replicat pe 2 replici
 * - Replicile sunt alese pe baza hash-ului fișierului
 * 
 * Utilizare:
 *   java MasterServer
 */
public class MasterServer implements MasterServerInterface {
    
    private static final int MASTER_PORT = 1099;
    private static final int REPLICATION_FACTOR = 2; // Numărul de replici pentru fiecare fișier
    
    // Lista de replici disponibile în sistem
    private List<ReplicaLoc> allReplicas;
    
    // Mapă pentru a reține replicile active (replica ID → stub RMI)
    private Map<Integer, ReplicaServerInterface> activeReplicas;
    
    // TODO 1C: Implementați catalogul de fișiere
    // Catalog: hash → lista de ID-uri ale replicilor care conțin fișierul
    // Hint: Folosiți Map<String, Set<Integer>>
    // Acest catalog ajută la:
    // - Știm exact pe ce replici se află fiecare fișier
    // - Putem citi de pe o replică disponibilă chiar dacă alta a căzut
    private Map<String, Set<Integer>> fileCatalog;
    
    /**
     * Constructor pentru MasterServer
     */
    public MasterServer() {
        // Inițializare listă replici (3 replici pe porturi diferite)
        allReplicas = new ArrayList<>();
        allReplicas.add(new ReplicaLoc("localhost", 1100, 0));
        allReplicas.add(new ReplicaLoc("localhost", 1101, 1));
        allReplicas.add(new ReplicaLoc("localhost", 1102, 2));
        
        activeReplicas = new ConcurrentHashMap<>();
        
        // TODO 1C: Inițializați fileCatalog
        fileCatalog = new ConcurrentHashMap<>();
        
        System.out.println("MasterServer inițializat cu " + allReplicas.size() + " replici configurate");
    }
    
    /**
     * Conectează la o replică și returnează stub-ul RMI
     * 
     * @param replica Informații despre replică
     * @return Stub-ul RMI al replicii sau null dacă conexiunea eșuează
     */
    private ReplicaServerInterface connectToReplica(ReplicaLoc replica) {
        try {
            Registry registry = LocateRegistry.getRegistry(replica.getHost(), replica.getPort());
            ReplicaServerInterface stub = (ReplicaServerInterface) registry.lookup(replica.getRegistryName());
            
            // Testăm conexiunea cu un ping
            stub.ping();
            
            return stub;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Selectează replicile pentru un hash dat
     * 
     * Această metodă folosește hash-ul pentru a determina pe ce replici
     * ar trebui să fie stocat fișierul, conform strategiei de replicare.
     * 
     * @param hash Hash-ul de 3 caractere
     * @return Lista de ReplicaLoc selectate pentru acest hash
     */
    private List<ReplicaLoc> selectReplicasForHash(String hash) {
        // Folosim hash-ul pentru a determina replicile (consistent hashing simplificat)
        int hashValue = Math.abs(hash.hashCode());
        int primaryIndex = hashValue % allReplicas.size();
        int secondaryIndex = (primaryIndex + 1) % allReplicas.size();
        
        List<ReplicaLoc> selected = new ArrayList<>();
        selected.add(allReplicas.get(primaryIndex));
        selected.add(allReplicas.get(secondaryIndex));
        
        return selected;
    }
    
    @Override
    public boolean write(String hash, String message) throws RemoteException {
        System.out.println("\n[MASTER] Cerere WRITE pentru hash: " + hash);
        
        // Selectează replicile pentru acest hash
        List<ReplicaLoc> targetReplicas = selectReplicasForHash(hash);
        System.out.println("[MASTER] Replici tinta: " + targetReplicas);
        
        boolean success = false;
        Set<Integer> successfulReplicas = new HashSet<>();
        
        // Încearcă să scrii pe fiecare replică selectată
        for (ReplicaLoc replica : targetReplicas) {
            try {
                // TODO 1B: Implementați tratarea replicilor căzute în write
                // Pași:
                // 1. Obțineți stub-ul replicii din activeReplicas SAU conectați-vă la replică
                // 2. Apelați replica.store(hash, message)
                // 3. Marcați scrierea ca reușită și adăugați replica în successfulReplicas
                // 4. Dacă apare RemoteException, tratați eroarea:
                //    - Afișați mesaj de eroare
                //    - Eliminați replica din activeReplicas
                //    - Continuați cu următoarea replică
                
                ReplicaServerInterface stub = activeReplicas.get(replica.getReplicaId());
                if (stub == null) {
                    stub = connectToReplica(replica);
                    if (stub != null) {
                        activeReplicas.put(replica.getReplicaId(), stub);
                    }
                }
                
                if (stub != null) {
                    stub.store(hash, message);
                    success = true;
                    successfulReplicas.add(replica.getReplicaId());
                    System.out.println("[MASTER] Scris pe " + replica);
                } else {
                    System.out.println("[MASTER] ✗ Nu s-a putut conecta la " + replica);
                }
                
            } catch (RemoteException e) {
                // TODO 1B: Tratati exceptia - replica este indisponibila
                System.out.println("[MASTER] Eroare la scrierea pe " + replica + ": " + e.getMessage());
                activeReplicas.remove(replica.getReplicaId());
            }
        }
        
        // TODO 1C: Actualizați catalogul de fișiere
        // Dacă scrierea a reușit pe cel puțin o replică, actualizați fileCatalog
        if (success) {
            fileCatalog.put(hash, successfulReplicas);
            System.out.println("[MASTER] Catalog actualizat: " + hash + " → " + successfulReplicas);
        }
        
        return success;
    }
    
    @Override
    public String read(String hash) throws RemoteException {
        System.out.println("\n[MASTER] Cerere READ pentru hash: " + hash);
        
        // TODO 1C: Folosiți catalogul de fișiere pentru a determina replicile
        // Verificați mai întâi în fileCatalog pe ce replici se află fișierul
        Set<Integer> catalogReplicas = fileCatalog.get(hash);
        
        List<ReplicaLoc> targetReplicas;
        if (catalogReplicas != null && !catalogReplicas.isEmpty()) {
            // Folosim catalogul pentru a găsi replicile
            targetReplicas = new ArrayList<>();
            for (Integer replicaId : catalogReplicas) {
                for (ReplicaLoc loc : allReplicas) {
                    if (loc.getReplicaId() == replicaId) {
                        targetReplicas.add(loc);
                        break;
                    }
                }
            }
            System.out.println("[MASTER] Replici din catalog: " + targetReplicas);
        } else {
            // Dacă nu avem în catalog, folosim selecția standard
            targetReplicas = selectReplicasForHash(hash);
            System.out.println("[MASTER] Replici țintă (calculat): " + targetReplicas);
        }
        
        // Încearcă să citești de pe fiecare replică
        for (ReplicaLoc replica : targetReplicas) {
            try {
                // TODO 1B: Implementați tratarea replicilor căzute în read
                // Similar cu write, dar aici apelați replica.retrieve(hash)
                // Dacă primiți un răspuns non-null, returnați-l imediat
                // Dacă apare RemoteException, eliminați replica și continuați
                
                ReplicaServerInterface stub = activeReplicas.get(replica.getReplicaId());
                if (stub == null) {
                    stub = connectToReplica(replica);
                    if (stub != null) {
                        activeReplicas.put(replica.getReplicaId(), stub);
                    }
                }
                
                if (stub != null) {
                    String message = stub.retrieve(hash);
                    if (message != null) {
                        System.out.println("[MASTER] Citit de pe " + replica);
                        return message;
                    }
                } else {
                    System.out.println("[MASTER] Nu s-a putut conecta la " + replica);
                }
                
            } catch (RemoteException e) {
                // TODO 1B: Tratati exceptia
                System.out.println("[MASTER] Eroare la citirea de pe " + replica + ": " + e.getMessage());
                activeReplicas.remove(replica.getReplicaId());
            }
        }
        
        System.out.println("[MASTER] Fisierul nu a fost gasit pe nicio replica disponibila");
        return null;
    }
    
    @Override
    public List<String> listStatus() throws RemoteException {
        List<String> status = new ArrayList<>();
        
        status.add("========== STARE SISTEM DFS ==========");
        status.add("Replici configurate: " + allReplicas.size());
        status.add("");
        
        // Verifica starea fiecarei replici
        for (ReplicaLoc replica : allReplicas) {
            try {
                ReplicaServerInterface stub = activeReplicas.get(replica.getReplicaId());
                if (stub == null) {
                    stub = connectToReplica(replica);
                    if (stub != null) {
                        activeReplicas.put(replica.getReplicaId(), stub);
                    }
                }
                
                if (stub != null) {
                    Set<String> hashes = stub.getAllHashes();
                    status.add("[ACTIV] " + replica);
                    status.add("  Fisiere stocate: " + hashes.size());
                    if (!hashes.isEmpty()) {
                        status.add("  Hash-uri: " + hashes);
                    }
                } else {
                    status.add("[INACTIV] " + replica + " (nu se poate conecta)");
                }
                
            } catch (Exception e) {
                status.add("[INACTIV] " + replica + " (" + e.getMessage() + ")");
                activeReplicas.remove(replica.getReplicaId());
            }
            status.add("");
        }
        
        // Afiseaza catalogul de fisiere
        status.add("========== CATALOG FISIERE ==========");
        if (fileCatalog.isEmpty()) {
            status.add("(Catalog gol)");
        } else {
            for (Map.Entry<String, Set<Integer>> entry : fileCatalog.entrySet()) {
                status.add("Hash: " + entry.getKey() + " -> Replici: " + entry.getValue());
            }
        }
        
        return status;
    }
    
    /**
     * Pornește MasterServer și îl înregistrează în RMI Registry
     */
    public void start() {
        try {
            // Exportă obiectul ca stub RMI
            MasterServerInterface stub = 
                (MasterServerInterface) UnicastRemoteObject.exportObject(this, 0);
            
            // Creează Registry pe portul standard
            Registry registry = LocateRegistry.createRegistry(MASTER_PORT);
            
            // Înregistrează stub-ul în Registry
            registry.rebind("MasterServer", stub);
            
            System.out.println("MasterServer pornit si inregistrat");
            System.out.println("  Port: " + MASTER_PORT);
            System.out.println("  Gata de a accepta cereri...\n");
            
        } catch (Exception e) {
            System.err.println("Eroare la pornirea MasterServer:");
            e.printStackTrace();
        }
    }
    
    /**
     * Main - pornește MasterServer
     */
    public static void main(String[] args) {
        MasterServer master = new MasterServer();
        master.start();
    }
}
