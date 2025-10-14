import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;


public class UDPClient {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Syntax: UDPClient <hostname> <port>");
            return;
        }

        String hostname = args[0];
        int port = Integer.parseInt(args[1]);
        int[] packetSizes = { 128, 512, 1024 }; 

        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress address = InetAddress.getByName(hostname);
            
            socket.setSoTimeout(5000);

            System.out.println("Testing RTT for server at " + hostname + ":" + port);

            for (int size : packetSizes) {
                try {
                    
                    byte[] sendBuffer = new byte[size];
                    DatagramPacket request = new DatagramPacket(sendBuffer, sendBuffer.length, address, port);

                    
                    long startTime = System.nanoTime();
                    socket.send(request);
                    System.out.println("Sent packet of size " + size + " bytes.");

                    
                    byte[] receiveBuffer = new byte[size];
                    DatagramPacket response = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                    socket.receive(response);

                    
                    long endTime = System.nanoTime();
                    long rtt = endTime - startTime;

                    System.out.println("Received echo for packet size " + size + " bytes.");
                    System.out.println("  Round-Trip Time: " + TimeUnit.NANOSECONDS.toMillis(rtt) + " ms (" + rtt
                            + " ns)");
                    System.out.println();

                } catch (SocketTimeoutException ex) {
                    System.err.println("Timeout error for packet size " + size + " bytes: " + ex.getMessage());
                } catch (IOException ex) {
                    System.err.println("Client error for packet size " + size + " bytes: " + ex.getMessage());
                    ex.printStackTrace();
                }
               
                Thread.sleep(1000);
            }

        } catch (IOException | InterruptedException ex) {
            System.err.println("Client error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}