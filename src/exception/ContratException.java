package exception;

public class ContratException extends Exception{
    private String numeroContrat;

    public ContratException(String message, String numeroContrat) {
        super(message);
        this.numeroContrat = numeroContrat;
    }

    public String getNumeroContrat() {
        return numeroContrat;
    }

    @Override
    public String toString() {
        return "ContratException [numeroContrat=" + numeroContrat + "] : "+getMessage();
    }

}
