/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bibliothequejavabeans;

import com.biblio.gestion.GestionEmprunt;
import com.biblio.gestion.GestionEtudiant;
import com.biblio.gestion.GestionLivre;
import com.biblio.gestion.GestionPenalite;
import com.biblio.gestion.GestionRecommendation;
import com.biblio.gestion.GestionStatistique;
import com.biblio.gui.BibliothequeGUI;
import com.biblio.main.Main;
import java.io.IOException;
import java.util.Scanner;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author Mahamadou
 */
public class BibliothequeJavaBeans {

    /**
     * @param args the command line arguments
     */
//    public static void main(String[] args) {
//        // TODO code application logic here
//    }
    public static void main(String[] args) {
        
//        Main m = new Main();
//        m.run();
        
        
        SwingUtilities.invokeLater(() -> {
            try {
                // Configuration supplémentaire pour un look plus moderne
                JFrame.setDefaultLookAndFeelDecorated(true);
                JDialog.setDefaultLookAndFeelDecorated(true);

                new BibliothequeGUI().setVisible(true);
//                BibliothequeGUI bgui = new BibliothequeGUI();
//                bgui.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        
        Main m = new Main();
        m.run();

    }

}
