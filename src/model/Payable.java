package model;

public interface Payable {
    void payer(double montant) throws Exception;
    double getMontantPaye();
    boolean estSolde();
}