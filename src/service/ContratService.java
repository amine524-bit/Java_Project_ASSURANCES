package service;

import database.DatabaseConnection;
import exception.ContratException;
import model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContratService {

    public Contrat creerContrat(String numero, TypeContrat type,
                                Client client, Vehicule vehicule,
                                List<GarantieOption> options)
            throws ContratException, SQLException {

        // Règle métier leasing
        if (vehicule.isLeasing() &&
                (type == TypeContrat.AU_TIERS ||
                        type == TypeContrat.AU_TIERS_INCENDIE_VOL)) {
            throw new ContratException(
                    "Véhicule leasing : TOUS_RISQUES ou DOMMAGES_COLLISION uniquement.",
                    numero);
        }

        Contrat contrat = new Contrat(numero, type, client, vehicule, options);
        double prime = contrat.getPrime();

        String sql = "INSERT INTO contrats "
                + "(numero, type_contrat, statut, prime, client_id, vehicule_immat) "
                + "VALUES (?, ?, 'ACTIF', ?, ?, ?)";

        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, numero);
        ps.setString(2, type.name());
        ps.setDouble(3, prime);
        ps.setInt(4, client.getId());
        ps.setString(5, vehicule.getImmatriculation());
        ps.executeUpdate();

        // ✅ Récupérer l'id généré et l'affecter au contrat
        ResultSet rs = ps.getGeneratedKeys();
        int contratId = 0;
        if (rs.next()) {
            contratId = rs.getInt(1);
            contrat.setId(contratId); // ← indispensable pour paiements/sinistres
        }

        // Insérer les options de garantie
        if (options != null && !options.isEmpty()) {
            String sqlOpt = "INSERT INTO contrat_options VALUES (?, ?)";
            PreparedStatement psOpt = conn.prepareStatement(sqlOpt);
            for (GarantieOption opt : options) {
                psOpt.setInt(1, contratId);
                psOpt.setString(2, opt.name());
                psOpt.executeUpdate();
            }
        }

        return contrat;
    }

    // Récupérer tous les contrats
    public ArrayList<Contrat> getTousLesContrats() throws SQLException {
        ArrayList<Contrat> contrats = new ArrayList<>();

        String sql = "SELECT c.*, "
                + "u.nom, u.email, u.telephone, u.adresse, "
                + "v.immatriculation, v.marque, v.modele, "
                + "v.leasing, v.est_neuf, v.valeur_a_neuf, v.valeur_venale "
                + "FROM contrats c "
                + "JOIN utilisateurs u ON c.client_id = u.id "
                + "JOIN vehicules v ON c.vehicule_immat = v.immatriculation";

        Connection conn = DatabaseConnection.getConnection();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            Client client = new Client(
                    rs.getInt("client_id"),
                    rs.getString("nom"),
                    rs.getString("email"),
                    rs.getString("telephone"),
                    rs.getString("adresse")
            );
            Vehicule vehicule = new Vehicule(
                    rs.getString("immatriculation"),
                    rs.getString("marque"),
                    rs.getString("modele"),
                    rs.getBoolean("leasing"),
                    rs.getBoolean("est_neuf"),
                    rs.getDouble("valeur_a_neuf"),
                    rs.getDouble("valeur_venale")
            );

            // ✅ Constructeur AVEC id — lit c.id depuis la BDD
            Contrat contrat = new Contrat(
                    rs.getInt("id"),
                    rs.getString("numero"),
                    TypeContrat.valueOf(rs.getString("type_contrat")),
                    StatutContrat.valueOf(rs.getString("statut")),
                    rs.getDouble("prime"),
                    client, vehicule, new ArrayList<>()
            );
            contrats.add(contrat);
        }
        return contrats;
    }
}