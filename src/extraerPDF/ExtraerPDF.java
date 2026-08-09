package extraerPDF ;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.FileOutputStream;

public class ExtraerPDF {
    public static void main(String[] args) {

    	  String servidor  = "localhost";       
          String base      = "DOCpqc";
          String usuario   = "PQCusu";
          String password  = "PQCusu456";
          String tabla     = "DOCUMENTO.MA_ARCHIVO_DOCPPAL";
          String columna   = "B_DOCUMENTO";
          String idRegistro = "0000000325";                // N_EMISION del cual se extraera el pdf
          
        String url = "jdbc:sqlserver://" + servidor + ":1433;"
                   + "databaseName=" + base + ";"
                   + "user=" + usuario + ";"
                   + "password=" + password + ";"
                   + "trustServerCertificate=true;";

        try {
        	
        	Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        	Connection conn = DriverManager.getConnection(url);
            System.out.println("Conectado a SQL Server!");

            PreparedStatement ps = conn.prepareStatement(
                "SELECT " + columna + " FROM " + tabla + " WHERE N_EMISION = ?"
            );
            ps.setString(1, idRegistro);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                byte[] pdfBytes = rs.getBytes(columna);

                String rutaSalida = "C:/output/Documento0000000453.pdf";  // Ruta de Salida para el archivo
                FileOutputStream fos = new FileOutputStream(rutaSalida);
                fos.write(pdfBytes);
                fos.close();

                System.out.println("PDF guardado en: " + rutaSalida);
            } else {
                System.out.println("No se encontró el registro.");
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


