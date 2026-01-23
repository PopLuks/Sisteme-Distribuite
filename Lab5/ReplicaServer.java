import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ReplicaServer - Server de replică care stochează date în memorie
 * 
 * Fiecare ReplicaServer:
 * - Stochează perechi (hash → mesaj) într-o mapă în memorie
 * - Se înregistrează în RMI Registry
 * - Răspunde la cereri de stocare și recuperare de la MasterServer
 * 
 * Stocare: Exclusiv în memorie (nu pe disc)
 * 
 * Utilizare:
 *   java ReplicaServer <replicaId> <port>
 *   Exemplu: java ReplicaServer 0 1100
 */
public class ReplicaServer implements ReplicaServerInterface {
    
    private int replicaId;
    private int port;
    
    // Stocare în memorie: hash → mesaj
    private Map<String, String> storage;
    
    /**
     * Constructor pentru ReplicaServer
     * 
     * @param replicaId ID-ul unic al acestei replici
     * @param port Portul pe care va asculta replica
     */
    public ReplicaServer(int replicaId, int port) {
        this.replicaId = replicaId;
        this.port = port;
        this.storage = new ConcurrentHashMap<>();
        
        System.out.println("ReplicaServer" + replicaId + " initializat pe portul " + port);
    }
    
    @Override
    public void store(String hash, String message) throws RemoteException {
        storage.put(hash, message);
        System.out.println("[Replica" + replicaId + "] Stocat: " + hash + " -> \"" + message + "\"");
    }
    
    @Override
    public String retrieve(String hash) throws RemoteException {
        String message = storage.get(hash);
        if (message != null) {
            System.out.println("[Replica" + replicaId + "] Recuperat: " + hash + " -> \"" + message + "\"");
        } else {
            System.out.println("[Replica" + replicaId + "] Nu exista: " + hash);
        }
        return message;
    }
    
    @Override
    public Set<String> getAllHashes() throws RemoteException {
        return storage.keySet();
    }
    
    @Override
    public boolean ping() throws RemoteException {
        return true;
    }
    
    /**
     * Pornește ReplicaServer și îl înregistrează în RMI Registry
     */
    public void start() {
        try {
            // Exportă obiectul ca stub RMI
            ReplicaServerInterface stub = 
                (ReplicaServerInterface) UnicastRemoteObject.exportObject(this, 0);
            
            // Creează sau localizează Registry pe portul specificat
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(port);
                System.out.println("RMI Registry creat pe portul " + port);
            } catch (RemoteException e) {
                registry = LocateRegistry.getRegistry(port);
                System.out.println("Conectat la RMI Registry existent pe portul " + port);
            }
            
            // Înregistrează stub-ul în Registry
            String name = "ReplicaServer" + replicaId;
            registry.rebind(name, stub);
            
            System.out.println("ReplicaServer" + replicaId + " pornit si inregistrat ca \"" + name + "\"");
            System.out.println("  Port: " + port);
            System.out.println("  Gata de a accepta cereri...\n");
            
        } catch (Exception e) {
            System.err.println("Eroare la pornirea ReplicaServer" + replicaId + ":");
            e.printStackTrace();
        }
    }
    
    /**
     * Main - pornește un ReplicaServer
     * 
     * @param args [0] replicaId, [1] port
     */
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Utilizare: java ReplicaServer <replicaId> <port>");
            System.out.println("Exemplu: java ReplicaServer 0 1100");
            return;
        }
        
        try {
            int replicaId = Integer.parseInt(args[0]);
            int port = Integer.parseInt(args[1]);
            
            ReplicaServer server = new ReplicaServer(replicaId, port);
            server.start();
            
        } catch (NumberFormatException e) {
            System.err.println("Eroare: replicaId și port trebuie să fie numere întregi");
        }
    }
}
