import java.io.Serializable;

/**
 * Clasa care reprezintă locația unei replici.
 * 
 * Conține informații despre hostname, port și ID-ul replicii.
 * Această clasă este serializabilă pentru a putea fi trimisă prin RMI.
 */
public class ReplicaLoc implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String host;
    private int port;
    private int replicaId;
    
    /**
     * Constructor pentru ReplicaLoc
     * 
     * @param host Hostname-ul unde rulează replica (de ex. "localhost")
     * @param port Portul pe care ascultă replica
     * @param replicaId ID-ul unic al replicii (0, 1, 2, etc.)
     */
    public ReplicaLoc(String host, int port, int replicaId) {
        this.host = host;
        this.port = port;
        this.replicaId = replicaId;
    }
    
    public String getHost() {
        return host;
    }
    
    public int getPort() {
        return port;
    }
    
    public int getReplicaId() {
        return replicaId;
    }
    
    /**
     * Returnează numele RMI al replicii pentru Registry lookup
     */
    public String getRegistryName() {
        return "ReplicaServer" + replicaId;
    }
    
    @Override
    public String toString() {
        return "Replica" + replicaId + " (" + host + ":" + port + ")";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ReplicaLoc other = (ReplicaLoc) obj;
        return replicaId == other.replicaId;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(replicaId);
    }
}
