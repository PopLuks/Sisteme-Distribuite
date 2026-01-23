import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.security.MessageDigest;
import java.util.List;
import java.util.Scanner;

/**
 * Client - Interfata pentru utilizator in sistemul DFS
 * 
 * Permite utilizatorului sa:
 * - Scrie mesaje in sistem (sunt replicate automat)
 * - Citeasca mesaje pe baza hash-ului
 * - Listeze starea sistemului
 * 
 * Clientul comunica exclusiv cu MasterServer, care coordoneaza
 * operatiile pe replici.
 * 
 * Utilizare:
 *   java Client
 */
public class Client {
    
    private static final String MASTER_HOST = "localhost";
    private static final int MASTER_PORT = 1099;
    
    private MasterServerInterface master;
    
    /**
     * Constructor - conecteaza la MasterServer
     */
    public Client() {
        try {
            Registry registry = LocateRegistry.getRegistry(MASTER_HOST, MASTER_PORT);
            master = (MasterServerInterface) registry.lookup("MasterServer");
            System.out.println("Conectat la MasterServer\n");
        } catch (Exception e) {
            System.err.println("Eroare la conectarea la MasterServer:");
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Calculeaza hash MD5 de 3 caractere pentru un mesaj
     * 
     * @param message Mesajul de hash-uit
     * @return Hash de 3 caractere (hex)
     */
    private String calculateHash(String message) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(message.getBytes());
            
            // Convertește primii 2 bytes în hex (4 caractere) și ia primele 3
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < 2 && i < hashBytes.length; i++) {
                String hex = Integer.toHexString(0xff & hashBytes[i]);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString().substring(0, 3);
            
        } catch (Exception e) {
            e.printStackTrace();
            return "000";
        }
    }
    
    /**
     * Gestioneaza operatia de WRITE
     * 
     * @param scanner Scanner pentru input utilizator
     */
    private void handleWrite(Scanner scanner) {
        System.out.print("Introduceti mesajul de stocat: ");
        scanner.nextLine(); // Consumă newline rămas
        String message = scanner.nextLine();
        
        if (message.isEmpty()) {
            System.out.println("Mesaj gol, operatie anulata.");
            return;
        }
        
        // Calculează hash-ul mesajului
        String hash = calculateHash(message);
        System.out.println("Hash calculat: " + hash);
        
        try {
            // Trimite către master
            boolean success = master.write(hash, message);
            
            if (success) {
                System.out.println("Mesaj stocat cu succes!");
                System.out.println("  Hash: " + hash);
                System.out.println("  Pentru a citi acest mesaj, folositi hash-ul: " + hash);
            } else {
                System.out.println("Eroare: nu s-a putut stoca mesajul pe nicio replica");
            }
            
        } catch (Exception e) {
            System.err.println("✗ Eroare la comunicarea cu MasterServer:");
            e.printStackTrace();
        }
    }
    
    /**
     * Gestioneaza operatia de READ
     * 
     * TODO 1A: Implementati metoda handleRead
     * 
     * Pasi de urmat:
     * 1. Cititi hash-ul de la utilizator (3 caractere)
     * 2. Apelati master.read(hash) pentru a obtine mesajul
     * 3. Afisati mesajul daca exista, sau un mesaj de eroare daca nu exista
     * 
     * Exemple de output:
     *   Succes: "Mesaj gasit: <mesajul>"
     *   Esec: "Niciun mesaj gasit pentru hash-ul <hash>"
     * 
     * @param scanner Scanner pentru input utilizator
     */
    private void handleRead(Scanner scanner) {
        System.out.print("Introduceti hash-ul (3 caractere): ");
        String hash = scanner.next();
        
        try {
            String message = master.read(hash);
            
            if (message != null) {
                System.out.println("Mesaj gasit: \"" + message + "\"");
            } else {
                System.out.println("Niciun mesaj gasit pentru hash-ul: " + hash);
            }
            
        } catch (Exception e) {
            System.err.println("Eroare la comunicarea cu MasterServer:");
            e.printStackTrace();
        }
    }
    
    /**
     * Gestioneaza operatia de LIST
     */
    private void handleList() {
        try {
            List<String> status = master.listStatus();
            
            System.out.println();
            for (String line : status) {
                System.out.println(line);
            }
            
        } catch (Exception e) {
            System.err.println("Eroare la comunicarea cu MasterServer:");
            e.printStackTrace();
        }
    }
    
    /**
     * Afiseaza meniul principal
     */
    private void printMenu() {
        System.out.println("\n==========================================");
        System.out.println("   SISTEM DE FISIERE DISTRIBUIT (DFS)");
        System.out.println("==========================================");
        System.out.println("1. WRITE - Scrie un mesaj nou");
        System.out.println("2. READ  - Citeste un mesaj (dupa hash)");
        System.out.println("3. LIST  - Afiseaza starea sistemului");
        System.out.println("4. EXIT  - Iesire");
        System.out.println("------------------------------------------");
        System.out.print("Alegeti optiunea: ");
    }
    
    /**
     * Ruleaza loop-ul principal al clientului
     */
    public void run() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        while (running) {
            printMenu();
            
            int choice;
            try {
                choice = scanner.nextInt();
            } catch (Exception e) {
                scanner.nextLine(); // Curata buffer-ul
                System.out.println("Optiune invalida!");
                continue;
            }
            
            switch (choice) {
                case 1:
                    handleWrite(scanner);
                    break;
                    
                case 2:
                    handleRead(scanner);
                    break;
                    
                case 3:
                    handleList();
                    break;
                    
                case 4:
                    System.out.println("\nLa revedere!");
                    running = false;
                    break;
                    
                default:
                    System.out.println("Optiune invalida!");
            }
        }
        
        scanner.close();
    }
    
    /**
     * Main - porneste clientul
     */
    public static void main(String[] args) {
        Client client = new Client();
        client.run();
    }
}
