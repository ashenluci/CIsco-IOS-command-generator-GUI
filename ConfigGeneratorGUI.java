import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ConfigGeneratorGUI {
    private JFrame frame;
    private JTextField hostnameField, secretField, consoleField, vtyField, usernameField, passwordField, domainNameField, bannerField;
    private JComboBox<String> deviceTypeComboBox, encryptionComboBox, routingComboBox;
    private JTextArea interfaceTextArea, routingTextArea, vlanTextArea;
    private JButton generateButton;
    
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                ConfigGeneratorGUI window = new ConfigGeneratorGUI();
                window.frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    public ConfigGeneratorGUI() {
        initialize();
    }
    
    private void initialize() {
        frame = new JFrame("Config Generator");
        frame.setBounds(100, 100, 500, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setLayout(new GridLayout(0, 2, 10, 10));
        
        // Basic configuration fields
        frame.getContentPane().add(new JLabel("Hostname:"));
        hostnameField = new JTextField();
        frame.getContentPane().add(hostnameField);
        
        frame.getContentPane().add(new JLabel("Secret Password:"));
        secretField = new JTextField();
        frame.getContentPane().add(secretField);
        
        frame.getContentPane().add(new JLabel("Console Password:"));
        consoleField = new JTextField();
        frame.getContentPane().add(consoleField);
        
        frame.getContentPane().add(new JLabel("VTY Password:"));
        vtyField = new JTextField();
        frame.getContentPane().add(vtyField);
        
        frame.getContentPane().add(new JLabel("Device Type:"));
        deviceTypeComboBox = new JComboBox<>(new String[]{"Router", "Switch"});
        frame.getContentPane().add(deviceTypeComboBox);
        
        // Interface configuration
        frame.getContentPane().add(new JLabel("Interfaces (name,ip,subnet,description):"));
        interfaceTextArea = new JTextArea(5, 20);
        frame.getContentPane().add(new JScrollPane(interfaceTextArea));
        
        // SSH configuration
        frame.getContentPane().add(new JLabel("Username:"));
        usernameField = new JTextField();
        frame.getContentPane().add(usernameField);
        
        frame.getContentPane().add(new JLabel("Password:"));
        passwordField = new JTextField();
        frame.getContentPane().add(passwordField);
        
        frame.getContentPane().add(new JLabel("Domain Name:"));
        domainNameField = new JTextField();
        frame.getContentPane().add(domainNameField);
        
        frame.getContentPane().add(new JLabel("Encryption:"));
        encryptionComboBox = new JComboBox<>(new String[]{"Yes", "No"});
        frame.getContentPane().add(encryptionComboBox);
        
        // Banner
        frame.getContentPane().add(new JLabel("Banner:"));
        bannerField = new JTextField();
        frame.getContentPane().add(bannerField);
        
        // Routing configuration
        frame.getContentPane().add(new JLabel("Routing (ID,area,network,wildcard):"));
        routingTextArea = new JTextArea(5, 20);
        frame.getContentPane().add(new JScrollPane(routingTextArea));
        
        frame.getContentPane().add(new JLabel("Routing Protocol:"));
        routingComboBox = new JComboBox<>(new String[]{"Yes", "No"});
        frame.getContentPane().add(routingComboBox);
        
        // VLAN configuration
        frame.getContentPane().add(new JLabel("VLANs (id,name):"));
        vlanTextArea = new JTextArea(5, 20);
        frame.getContentPane().add(new JScrollPane(vlanTextArea));
        
        // Generate button
        generateButton = new JButton("Generate Configuration");
        frame.getContentPane().add(generateButton);
        
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    generateConfig();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });
    }
    
    private void generateConfig() throws IOException {
        String dirPath = Paths.get("").toAbsolutePath().toString();
        
        String hostname = hostnameField.getText();
        String secret = secretField.getText();
        String console = consoleField.getText();
        String vty = vtyField.getText();
        String deviceType = (String) deviceTypeComboBox.getSelectedItem();
        
        List<InterfaceConfig> interfaceList = new ArrayList<>();
        for (String line : interfaceTextArea.getText().split("\n")) {
            String[] parts = line.split(",");
            if (parts.length == 4) {
                interfaceList.add(new InterfaceConfig(parts[0], parts[1], parts[2], parts[3]));
            }
        }
        
        String username = usernameField.getText();
        String password = passwordField.getText();
        String domainName = domainNameField.getText();
        String encryption = (String) encryptionComboBox.getSelectedItem();
        
        String banner = bannerField.getText();
        
        List<RoutingConfig> routingList = new ArrayList<>();
        for (String line : routingTextArea.getText().split("\n")) {
            String[] parts = line.split(",");
            if (parts.length == 4) {
                RoutingConfig routingConfig = new RoutingConfig(parts[0]);
                routingConfig.addArea(new RoutingArea(parts[1], parts[2], parts[3]));
                routingList.add(routingConfig);
            }
        }
        
        List<Integer> vlanIds = new ArrayList<>();
        List<String> vlanNames = new ArrayList<>();
        for (String line : vlanTextArea.getText().split("\n")) {
            String[] parts = line.split(",");
            if (parts.length == 2) {
                vlanIds.add(Integer.parseInt(parts[0]));
                vlanNames.add(parts[1]);
            }
        }
        
        FileWriter writer = new FileWriter(hostname + ".txt");
        
        writer.write("enable\nconfigure terminal\n!\nhostname " + hostname + "\n!\n");
        writer.write("no ip domain lookup\n");
        writer.write("enable secret " + secret + "\n!\n");
        writer.write("banner motd #" + banner + "#\n!\n");
        writer.write("username " + username + " privilege 15 password 0 " + password + "\n!\n");
        
        for (InterfaceConfig config : interfaceList) {
            writer.write("interface " + config.getInterfaceName() + "\n");
            writer.write("ip address " + config.getIp() + " " + config.getSubnetmask() + "\n");
            writer.write("description " + config.getDescription() + "\n");
            writer.write("no shutdown\n!\n");
        }
        
        writer.write("ip domain name " + domainName + "\n");
        writer.write("line console 0\nexec-timeout 0 0\nprivilege level 15\npassword " + console + "\nlogin\nlogging synchronous\n!\n");
        writer.write("line vty 0 15\npassword " + vty + "\nlogin local\ntransport input ssh\n!\n");
        
        if ("Yes".equalsIgnoreCase(encryption)) {
            writer.write("service password-encryption\n!\n");
        } else {
            writer.write("no service password-encryption\n!\n");
        }
        
        for (RoutingConfig routingConfig : routingList) {
            writer.write("router ospf " + routingConfig.getRouterID() + "\n");
            for (RoutingArea area : routingConfig.getAreas()) {
                writer.write("network " + area.getNetworkAddress() + " " + area.getWildcardMask() + " area " + area.getRouterArea() + "\n");
            }
        }
        
        for (int i = 0; i < vlanIds.size(); i++) {
            writer.write("vlan " + vlanIds.get(i) + "\nname " + vlanNames.get(i) + "\n!\n");
        }
        
        writer.write("crypto key generate rsa general-keys modulus 2048\nip ssh version 2\n!\ndo write");
        writer.close();
        
        JOptionPane.showMessageDialog(frame, "Configuration file generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    static class InterfaceConfig {
        private String interfaceName;
        private String ip;
        private String subnetmask;
        private String description;

        public InterfaceConfig(String interfaceName, String ip, String subnetmask, String description) {
            this.interfaceName = interfaceName;
            this.ip = ip;
            this.subnetmask = subnetmask;
            this.description = description;
        }

        public String getInterfaceName() {
            return interfaceName;
        }

        public String getIp() {
            return ip;
        }

        public String getSubnetmask() {
            return subnetmask;
        }

        public String getDescription() {
            return description;
        }
    }

    static class RoutingConfig {
        private String routerID;
        private List<RoutingArea> areas;

        public RoutingConfig(String routerID) {
            this.routerID = routerID;
            this.areas = new ArrayList<>();
        }

        public void addArea(RoutingArea area) {
            areas.add(area);
        }

        public String getRouterID() {
            return routerID;
        }

        public List<RoutingArea> getAreas() {
            return areas;
        }
    }

    static class RoutingArea {
        private String routerArea;
        private String networkAddress;
        private String wildcardMask;

        public RoutingArea(String routerArea, String networkAddress, String wildcardMask) {
            this.routerArea = routerArea;
            this.networkAddress = networkAddress;
            this.wildcardMask = wildcardMask;
        }

        public String getRouterArea() {
            return routerArea;
        }

        public String getNetworkAddress() {
            return networkAddress;
        }

        public String getWildcardMask() {
            return wildcardMask;
        }
    }
}
