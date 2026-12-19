package mybengkel.view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import mybengkel.dao.PetugasDao;
import mybengkel.model.Petugas;

/** Form login petugas. */
public class LoginForm extends JFrame {

    private final JTextField txtUser = new JTextField(16);
    private final JPasswordField txtPass = new JPasswordField(16);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginForm() {
        super("MyBengkel - Login Petugas");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel judul = new JLabel("MyBengkel - Servis Motor", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        judul.setBorder(BorderFactory.createEmptyBorder(14, 10, 4, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Username"), g);
        g.gridx = 1; form.add(txtUser, g);
        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Password"), g);
        g.gridx = 1; form.add(txtPass, g);

        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);
        g.gridx = 1; g.gridy = 2; g.anchor = GridBagConstraints.EAST; form.add(btnLogin, g);

        add(judul, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            UiUtil.peringatan(this, "Username dan password wajib diisi.");
            return;
        }
        try {
            Petugas p = petugasDao.login(user, pass);
            if (p == null) {
                UiUtil.peringatan(this, "Username atau password salah.");
                return;
            }
            new MenuUtama(p).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            UiUtil.error(this, ex);
        }
    }
}
