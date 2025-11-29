package tp2.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import tp2.domain.Country;

public class CountryDAO {
	public  List<Country> get() {
		List<Country> countries= new ArrayList<Country>();
		try (Connection conn = DB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT country_id, country FROM country")) {

            while (rs.next()) {
                Country c = new Country(rs.getInt("country_id"),rs.getString("country"));
            	countries.add(c);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return countries;
	}
	
	
	public  Country get(int id) {
	    Country country = null;
	    String sql = "SELECT country_id, country FROM country WHERE country_id = ?";
	    
	    try (Connection conn = DB.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setInt(1, id);
	        
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                country = new Country(
	                    rs.getInt("country_id"), 
	                    rs.getString("country")
	                );
	            }
	        }
	    } catch (SQLException e) {
	        System.err.println("Erreur lors de la récupération du pays ID: " + id);
	        e.printStackTrace();
	    }
	    return country;
	}
	
	public int add(String country) throws SQLException{
	    String sql = "INSERT INTO country (country) VALUES (?)";
	    
	    try (Connection conn = DB.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	        
	        stmt.setString(1, country);
	        int rowsAffected = stmt.executeUpdate();
	        // INSERT → retourne 1 
	        
	        if (rowsAffected > 0) {
	            // Récupérer l'ID auto-généré
	            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
	                if (generatedKeys.next()) {
	                    return generatedKeys.getInt(1);
	                }
	            }
	        }
	        
	    } catch (SQLException e) {
	        System.err.println("Erreur lors de l'ajout du pays: " + e.getMessage());
	        e.printStackTrace();
	    }
        throw new SQLException("L'insertion du pays a échoué, aucune ligne affectée.");

	}
	public boolean edit(int id, String nom) {
	    String sql = "UPDATE country SET country = ? WHERE country_id = ?";
	    
	    try (Connection conn = DB.getConnection();
	         PreparedStatement stmt = conn.prepareStatement(sql)) {
	        
	        stmt.setString(1, nom);
	        stmt.setInt(2, id);
	        
	        int rowsAffected = stmt.executeUpdate();
	        // UPDATE → retourne le nombre de lignes modifiées  
	        return rowsAffected > 0;
	        
	    } catch (SQLException e) {
	        System.err.println("Erreur lors de la modification du pays ID: " + id);
	        e.printStackTrace();
	        return false;
	    }
	}
	
	public boolean delete(int id) {
		String sql="DELETE from country where country_id=?";
		
		try(Connection conn =DB.getConnection();PreparedStatement stmt=conn.prepareStatement(sql)){
			
			stmt.setInt(1, id);
	        // DELETE → retourne le nombre de lignes supprimées
			int rowsAffected= stmt.executeUpdate();
			return rowsAffected > 0;
		}catch(SQLException e) {
			 System.err.println("Erreur lors de la suppresion du pays ID: " + id);
		        e.printStackTrace();
		        return false;
		}
	}
}
