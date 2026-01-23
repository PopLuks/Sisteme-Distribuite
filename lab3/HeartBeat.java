import java.io.*;
import java.net.*;
import java.util.*;

/**
 * Laborator 3 - Sisteme Distribuite
 * Implementare mecanism Heartbeat
 * 
 * Compilare: javac HeartBeat.java
 * Rulare:    java HeartBeat <id>
 * 
 * Exemple:
 *   Terminal 1: java HeartBeat 1
 *   Terminal 2: java HeartBeat 2
 *   Terminal 3: java HeartBeat 3
 */
public class HeartBeat implements Runnable {
    static int self_id = -1;
    static int server_Port = 5533;
    String operation;
    static HashMap<Integer, String> processes = new HashMap<Integer, String>();
    static HashMap<Integer, Long> lastHeartbeat = new HashMap<Integer, Long>();
    static HashMap<Integer, Boolean> processStatus = new HashMap<Integer, Boolean>();
    static String my_ip;
    static final long HEARTBEAT_TIMEOUT = 5000;
    static final long HEARTBEAT_INTERVAL = 1500;
    static boolean running = true;

    public HeartBeat(String operation) {
        this.operation = operation;
    }

    static void initialize() throws UnknownHostException, IOException {
        System.out.println("=== Initializare Heartbeat System ===");
        
        try (final DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            my_ip = socket.getLocalAddress().getHostAddress();
        }
        
        System.out.println("Adresa IP: " + my_ip);
        InetAddress iAddress = InetAddress.getLocalHost();
        System.out.println("Hostname: " + iAddress.getHostName());
        
        // Configurare procese - MODIFICATI cu IP-urile reale pentru masini diferite
        processes.put(1, "192.168.37.116");
        processes.put(2, "192.168.37.113");
        processes.put(3, "192.168.37.112");
        
        // Pentru testare locala: fiecare proces are port diferit
        server_Port = 5533 + self_id - 1;
        
        System.out.println("Self ID: " + self_id);
        System.out.println("Port: " + server_Port);
        
        for (int key : processes.keySet()) {
            if (key != self_id) {
                processStatus.put(key, false);
                lastHeartbeat.put(key, 0L);
            }
        }
        System.out.println("Initializare completa!\n");
    }

    private void runReceiver() {
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(server_Port);
            System.out.println("[RECEIVER] Pornit pe portul " + server_Port);
            
            while (running) {
                try {
                    Socket socket = serverSocket.accept();
                    new Thread(() -> handleClient(socket)).start();
                } catch (IOException e) {
                    if (running) System.err.println("[RECEIVER] Eroare: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[RECEIVER] Eroare pornire: " + e.getMessage());
        } finally {
            if (serverSocket != null) {
                try { serverSocket.close(); } catch (IOException e) {}
            }
        }
    }

    private void handleClient(Socket socket) {
        try {
            DataInputStream in = new DataInputStream(socket.getInputStream());
            String option = in.readUTF();
            
            if (option.equals("heartbeat")) {
                int sender = Integer.parseInt(in.readUTF());
                lastHeartbeat.put(sender, System.currentTimeMillis());
                
                if (!processStatus.getOrDefault(sender, false)) {
                    System.out.println("\n[HEARTBEAT] Procesul " + sender + " (" + 
                                     processes.get(sender) + ") este ONLINE");
                    processStatus.put(sender, true);
                    System.out.print("> ");
                }
            } else if (option.equals("message")) {
                int sender = Integer.parseInt(in.readUTF());
                String message = in.readUTF();
                System.out.println("\n[MESSAGE] De la procesul " + sender + ": " + message);
                System.out.print("> ");
            }
            socket.close();
        } catch (IOException e) {
            System.err.println("[RECEIVER] Eroare procesare: " + e.getMessage());
        }
    }

    private void runHeartbeat() {
        System.out.println("[HEARTBEAT] Thread pornit");
        
        while (running) {
            for (int key : processes.keySet()) {
                if (key != self_id) {
                    String destination_server = processes.get(key);
                    int targetPort = 5533 + key - 1; // port specific fiecarui proces
                    
                    try {
                        Socket socket = new Socket();
                        socket.connect(new InetSocketAddress(destination_server, targetPort), 2000);
                        
                        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
                        out.writeUTF("heartbeat");
                        out.writeUTF(self_id + "");
                        out.flush();
                        socket.close();
                        
                    } catch (IOException e) {
                        if (processStatus.getOrDefault(key, false)) {
                            System.out.println("\n*** Procesul " + key + " (" + 
                                             destination_server + ") a ESUAT! ***");
                            processStatus.put(key, false);
                            System.out.print("> ");
                        }
                    }
                }
            }
            
            try {
                Thread.sleep(HEARTBEAT_INTERVAL);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void runMonitor() {
        System.out.println("[MONITOR] Thread pornit");
        
        while (running) {
            long currentTime = System.currentTimeMillis();
            
            for (int key : processes.keySet()) {
                if (key != self_id) {
                    Long lastTime = lastHeartbeat.get(key);
                    if (lastTime != null && lastTime > 0) {
                        if (currentTime - lastTime > HEARTBEAT_TIMEOUT) {
                            if (processStatus.getOrDefault(key, false)) {
                                System.out.println("\n*** TIMEOUT: Procesul " + key + 
                                                 " nu mai raspunde! ***");
                                processStatus.put(key, false);
                                System.out.print("> ");
                            }
                        }
                    }
                }
            }
            
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void runConsole() {
        System.out.println("[CONSOLE] Thread pornit\n");
        System.out.println("Comenzi:");
        System.out.println("  send <id> <mesaj> - Trimite mesaj");
        System.out.println("  status            - Status procese");
        System.out.println("  exit              - Inchide procesul\n");
        
        Scanner scanner = new Scanner(System.in);
        
        while (running) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) continue;
            
            String[] parts = input.split(" ", 3);
            String command = parts[0].toLowerCase();
            
            if (command.equals("exit") || command.equals("quit")) {
                System.out.println("Inchidere proces...");
                running = false;
                System.exit(0);
                
            } else if (command.equals("status")) {
                System.out.println("\n=== Status Procese ===");
                System.out.println("Procesul curent: " + self_id);
                for (int key : processes.keySet()) {
                    if (key != self_id) {
                        String status = processStatus.getOrDefault(key, false) ? "ONLINE" : "OFFLINE";
                        System.out.println("Proces " + key + ": " + status);
                    }
                }
                System.out.println();
                
            } else if (command.equals("send")) {
                if (parts.length < 3) {
                    System.out.println("Utilizare: send <id> <mesaj>");
                    continue;
                }
                
                try {
                    int targetId = Integer.parseInt(parts[1]);
                    String message = parts[2];
                    
                    if (targetId == self_id) {
                        System.out.println("Nu puteti trimite mesaj catre dvs. insusi!");
                        continue;
                    }
                    
                    if (!processes.containsKey(targetId)) {
                        System.out.println("Proces cu ID " + targetId + " nu exista!");
                        continue;
                    }
                    
                    if (!processStatus.getOrDefault(targetId, false)) {
                        System.out.println("Avertisment: Procesul " + targetId + " este OFFLINE!");
                    }
                    
                    sendMessage(targetId, message);
                    
                } catch (NumberFormatException e) {
                    System.out.println("ID invalid!");
                }
                
            } else {
                System.out.println("Comanda necunoscuta: " + command);
            }
        }
        
        scanner.close();
    }

    private void sendMessage(int targetId, String message) {
        String destination = processes.get(targetId);
        int targetPort = 5533 + targetId - 1;
        
        try {
            Socket socket = new Socket();
            socket.connect(new InetSocketAddress(destination, targetPort), 2000);
            
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            out.writeUTF("message");
            out.writeUTF(self_id + "");
            out.writeUTF(message);
            out.flush();
            socket.close();
            
            System.out.println("Mesaj trimis catre procesul " + targetId);
            
        } catch (IOException e) {
            System.out.println("Eroare trimitere mesaj: " + e.getMessage());
        }
    }

    public void run() {
        if (operation.equals("receiver")) {
            runReceiver();
        } else if (operation.equals("heartbeat")) {
            runHeartbeat();
        } else if (operation.equals("monitor")) {
            runMonitor();
        } else if (operation.equals("console")) {
            runConsole();
        }
    }

    public static void main(String args[]) throws Exception {
        if (args.length == 0) {
            System.out.println("Utilizare: java HeartBeat <id>");
            System.out.println("Exemple: java HeartBeat 1");
            return;
        }
        
        self_id = Integer.parseInt(args[0]);
        
        Thread.sleep(100);
        initialize();
        
        new Thread(new HeartBeat("receiver")).start();
        new Thread(new HeartBeat("heartbeat")).start();
        new Thread(new HeartBeat("monitor")).start();
        
        Thread.sleep(500);
        new HeartBeat("console").run();
    }
}