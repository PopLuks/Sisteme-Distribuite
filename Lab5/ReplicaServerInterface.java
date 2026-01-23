import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Set;

/**
 * Interfața RMI pentru ReplicaServer
 * 
 * Fiecare ReplicaServer stochează perechi (hash → mesaj) în memorie.
 * MasterServer comunică cu replicile pentru a stoca și recupera date.
 */
public interface ReplicaServerInterface extends Remote {
    
    /**
     * Stochează un mesaj pe această replică.
     * 
     * @param hash Hash-ul de 3 caractere care identifică fișierul
     * @param message Mesajul de stocat
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    void store(String hash, String message) throws RemoteException;
    
    /**
     * Recuperează un mesaj de pe această replică.
     * 
     * @param hash Hash-ul de 3 caractere al fișierului
     * @return Mesajul asociat hash-ului sau null dacă nu există
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    String retrieve(String hash) throws RemoteException;
    
    /**
     * Returnează toate hash-urile stocate pe această replică.
     * 
     * @return Set-ul de hash-uri stocate
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    Set<String> getAllHashes() throws RemoteException;
    
    /**
     * Verifică dacă replica este activă (pentru health check).
     * 
     * @return true întotdeauna (dacă metoda poate fi apelată, replica e activă)
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    boolean ping() throws RemoteException;
}
