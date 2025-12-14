/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pacote;

import java.awt.Toolkit;

/**
 *
 * @author Mateus
 */
public class Run {
    public static void main(String[] args){
     FRMSala FrmSala = new FRMSala();
        Toolkit tk = Toolkit.getDefaultToolkit();
        FrmSala.setBounds(
            (int) ((tk.getScreenSize().getWidth() / 2) - (FrmSala.getWidth() / 2)),
            (int) ((tk.getScreenSize().getHeight() / 2) - (FrmSala.getHeight() / 2)),
            FrmSala.getWidth(),
            FrmSala.getHeight()
        );
        FrmSala.setVisible(true);
    }
    
}
