import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interfața RMI pentru MasterServer
 * 
 * MasterServer gestionează cataloagele de fișiere și coordonează replicile.
 * Clientul comunică cu MasterServer pentru operații de scriere, citire și listare.
 */
public interface MasterServerInterface extends Remote {
    
    /**
     * Scrie un mesaj în sistemul distribuit de fișiere.
     * 
     * @param hash Hash-ul de 3 caractere care servește ca identificator al fișierului
     * @param message Mesajul care trebuie stocat
     * @return true dacă scrierea a reușit pe cel puțin o replică
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    boolean write(String hash, String message) throws RemoteException;
    
    /**
     * Citește un mesaj din sistemul distribuit de fișiere.
     * 
     * @param hash Hash-ul de 3 caractere al fișierului de citit
     * @return Mesajul asociat hash-ului sau null dacă nu există
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    String read(String hash) throws RemoteException;
    
    /**
     * Listează starea tuturor replicilor și informații despre fișierele stocate.
     * 
     * @return Lista de string-uri cu informații despre fiecare replică
     * @throws RemoteException în caz de eroare de comunicare RMI
     */
    List<String> listStatus() throws RemoteException;
}
