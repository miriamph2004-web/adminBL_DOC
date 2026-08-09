package insertPDF;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.io.File;
import java.io.FileInputStream;

public class InsertPDF {
    public static void main(String[] args) {

        String servidor   = "localhost";
        String base       = "DOCpqc";
        String usuario    = "PQCusu";
        String password   = "PQCusu456";
        String tabla      = "DOCUMENTO.MA_ARCHIVO_DOCPPAL";
        String columna    = "B_DOCUMENTO";

        // Ruta del PDF que se guardara en la BD
        String rutaPDF = "C:/output/DocumentoRSA.pdf";
        // Datos de la conexion
        String url = "jdbc:sqlserver://" + servidor + ":1433;"
                + "databaseName=" + base + ";"
                + "user=" + usuario + ";"
                + "password=" + password + ";"
                + "trustServerCertificate=true;";

        try {
            // Leer el PDF como bytes
            File archivoPDF = new File(rutaPDF);
            FileInputStream fis = new FileInputStream(archivoPDF);
            byte[] pdfBytes = new byte[(int) archivoPDF.length()];
            fis.read(pdfBytes);
            fis.close();

            Connection conn = DriverManager.getConnection(url);
            System.out.println("Conectado a SQL Server");

            // Si el registro ya existe hacer UPDATE                   
            PreparedStatement ps = conn.prepareStatement(
            		"UPDATE " + tabla + " SET " + columna + " = ?, C_ESTADO_FIRMA = 0 " +
            			    "WHERE n_emision BETWEEN ? AND ?"
            	);

            
            // Los rangos para los Datasets son:
            // M1: Del NUM_EMI '0000000325' al NUM_EMI '0000000349' Fechas: 01/06/2021 al 02/06/2021
            // M2: Del NUM_EMI '0000000350' al NUM_EMI '0000000534' Fechas: 03/06/2021 al 08/06/2021
            // M3: Del NUM_EMI '0000000465' al NUM_EMI '0000000800' Fechas: 09/06/2021 al 15/06/2021
            
            	// 1. PDF en bytes
            	ps.setBytes(1, pdfBytes);

            	// 2. Límite inferior del rango, Num_emi de inicio
            	ps.setString(2, "0000000325");

            	// 3. Límite superior del rango Num_emi de fin
            	ps.setString(3, "0000000800");

            	int filas = ps.executeUpdate();
            	System.out.println("PDF guardado en BD Filas afectadas: " + filas);
            
            ps.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}