/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ems;

/**
 *
 * @author kriaa
 */
public class EMS {

    /**
     * @param args the command line arguments
     */
    
public static void main(String[] args) {

    java.sql.Connection con = DBConnection.getConnection();

    if (con != null) {
        System.out.println("EMS Database Working!");

        try {
            con.close();
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

    } else {
        System.out.println("Connection Failed!");
    }


        // TODO code application logic here
    }
    
}
