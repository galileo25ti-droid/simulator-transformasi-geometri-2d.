package simulatortransformasi2d;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
public class SimulatorTransformasi2D extends JFrame {
    private JComboBox<String> objek;
    private JComboBox<String> transformasi;
    private JTextField nilai1, nilai2;
    private JTextArea hasil;
    private JLabel determinanLabel;
    private PanelGambar panelGambar;

    private double[][] matriks = {{1, 0}, {0, 1}};
    private double[][] titikAwal;
    private double[][] titikHasil;

    public SimulatorTransformasi2D() {

        setTitle("Simulator Transformasi Geometri 2D");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "SIMULATOR TRANSFORMASI GEOMETRI 2D",
            SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 22));
        add(judul, BorderLayout.NORTH);

        JPanel kontrol = new JPanel();
        kontrol.setLayout(new BoxLayout(kontrol, BoxLayout.Y_AXIS));
        kontrol.setBorder(new EmptyBorder(15, 15, 15, 15));
        kontrol.setPreferredSize(new Dimension(250, 400));

        objek = new JComboBox<>(
            new String[]{"Segitiga", "Persegi"}
        );

        transformasi = new JComboBox<>(
            new String[]{
                "Rotasi",
                "Scaling",
                "Refleksi Sumbu X",
                "Refleksi Sumbu Y",
                "Shear"
            }
        );

        nilai1 = new JTextField("45");
        nilai2 = new JTextField("1.5");

        kontrol.add(new JLabel("Pilih Objek:"));
        kontrol.add(objek);
        kontrol.add(Box.createVerticalStrut(10));

        kontrol.add(new JLabel("Jenis Transformasi:"));
        kontrol.add(transformasi);
        kontrol.add(Box.createVerticalStrut(10));

        kontrol.add(new JLabel("Nilai 1:"));
        kontrol.add(nilai1);
        kontrol.add(Box.createVerticalStrut(10));

        kontrol.add(new JLabel("Nilai 2:"));
        kontrol.add(nilai2);
        kontrol.add(Box.createVerticalStrut(15));

        JButton proses = new JButton("Terapkan Transformasi");
        JButton reset = new JButton("Reset");
        JButton hitung = new JButton("Hitung Determinan");

        kontrol.add(proses);
        kontrol.add(Box.createVerticalStrut(8));
        kontrol.add(reset);
        kontrol.add(Box.createVerticalStrut(8));
        kontrol.add(hitung);

        add(kontrol, BorderLayout.WEST);

        panelGambar = new PanelGambar();
        add(panelGambar, BorderLayout.CENTER);

        hasil = new JTextArea(7, 30);
        hasil.setEditable(false);

        determinanLabel = new JLabel("Determinan: 1.00");

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(new EmptyBorder(5, 10, 10, 10));
        bawah.add(new JScrollPane(hasil), BorderLayout.CENTER);
        bawah.add(determinanLabel, BorderLayout.SOUTH);

        add(bawah, BorderLayout.SOUTH);

        objek.addActionListener(e -> {
            muatObjek();
            prosesTransformasi();
        });

        proses.addActionListener(e -> prosesTransformasi());

        reset.addActionListener(e -> {
            matriks = new double[][]{{1, 0}, {0, 1}};
            titikHasil = salin(titikAwal);
            hasil.setText("Objek berhasil direset.");
            determinanLabel.setText("Determinan: 1.00");
            panelGambar.repaint();
        });

        hitung.addActionListener(e -> tampilkanDeterminan());

        muatObjek();
    }

    private void muatObjek() {

        if (objek.getSelectedIndex() == 1) {

            titikAwal = new double[][]{
                {-2, 2, 2, -2},
                {-2, -2, 2, 2}
            };

        } else {

            titikAwal = new double[][]{
                {-2, 2, 0},
                {-2, -2, 2}
            };
        }

        titikHasil = salin(titikAwal);
        panelGambar.repaint();
    }

    private void prosesTransformasi() {

        try {

            double a = Double.parseDouble(
                nilai1.getText().replace(',', '.')
            );

            double b = Double.parseDouble(
                nilai2.getText().replace(',', '.')
            );

            String jenis = (String) transformasi.getSelectedItem();

            switch (jenis) {

                case "Rotasi":

                    double sudut = Math.toRadians(a);

                    matriks = new double[][]{
                        {Math.cos(sudut), -Math.sin(sudut)},
                        {Math.sin(sudut), Math.cos(sudut)}
                    };

                    break;

                case "Scaling":

                    matriks = new double[][]{
                        {a, 0},
                        {0, b}
                    };

                    break;

                case "Refleksi Sumbu X":

                    matriks = new double[][]{
                        {1, 0},
                        {0, -1}
                    };

                    break;

                case "Refleksi Sumbu Y":

                    matriks = new double[][]{
                        {-1, 0},
                        {0, 1}
                    };

                    break;

                case "Shear":

                    matriks = new double[][]{
                        {1, a},
                        {b, 1}
                    };

                    break;
            }

            titikHasil = perkalian(matriks, titikAwal);

            double det = determinan(matriks);

            determinanLabel.setText(
                String.format("Determinan: %.4f", det)
            );

            StringBuilder teks = new StringBuilder();

            teks.append("MATRIKS TRANSFORMASI\n");

            teks.append(String.format(
                "[ %.3f  %.3f ]%n",
                matriks[0][0], matriks[0][1]
            ));

            teks.append(String.format(
                "[ %.3f  %.3f ]%n%n",
                matriks[1][0], matriks[1][1]
            ));

            teks.append("HASIL KOORDINAT\n");

            for (int i = 0; i < titikAwal[0].length; i++) {

                teks.append(String.format(
                    "Titik %d: (%.2f, %.2f) -> (%.2f, %.2f)%n",
                    i + 1,
                    titikAwal[0][i],
                    titikAwal[1][i],
                    titikHasil[0][i],
                    titikHasil[1][i]
                ));
            }

            hasil.setText(teks.toString());

            panelGambar.repaint();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Masukkan angka yang benar!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private double[][] perkalian(double[][] A, double[][] B) {

        double[][] C = new double[A.length][B[0].length];

        for (int i = 0; i < A.length; i++) {

            for (int j = 0; j < B[0].length; j++) {

                for (int k = 0; k < A[0].length; k++) {

                    C[i][j] += A[i][k] * B[k][j];

                }
            }
        }

        return C;
    }

    private double determinan(double[][] A) {

        return A[0][0] * A[1][1]
             - A[0][1] * A[1][0];
    }

    private double[][] salin(double[][] A) {

        double[][] B = new double[A.length][A[0].length];

        for (int i = 0; i < A.length; i++) {

            System.arraycopy(A[i], 0, B[i], 0, A[i].length);

        }

        return B;
    }

    private void tampilkanDeterminan() {

        double det = determinan(matriks);

        String pesan = Math.abs(det) < 0.0000001
            ? "Matriks singular dan tidak memiliki invers."
            : "Matriks nonsingular dan memiliki invers.";

        JOptionPane.showMessageDialog(
            this,
            "Determinan = " + det + "\n" + pesan
        );
    }

    class PanelGambar extends JPanel {

        public PanelGambar() {

            setBackground(Color.WHITE);

            setBorder(
                BorderFactory.createTitledBorder(
                    "Visualisasi Bidang Kartesius"
                )
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            int tengahX = getWidth() / 2;
            int tengahY = getHeight() / 2;
            int skala = 40;

            g2.setColor(Color.LIGHT_GRAY);

            for (int x = 0; x < getWidth(); x += skala) {
                g2.drawLine(x, 0, x, getHeight());
            }

            for (int y = 0; y < getHeight(); y += skala) {
                g2.drawLine(0, y, getWidth(), y);
            }

            g2.setColor(Color.BLACK);

            g2.drawLine(
                0, tengahY, getWidth(), tengahY
            );

            g2.drawLine(
                tengahX, 0, tengahX, getHeight()
            );

            g2.drawString("X", getWidth() - 20, tengahY - 10);
            g2.drawString("Y", tengahX + 10, 20);

            gambarObjek(
                g2, titikAwal,
                Color.BLUE, tengahX, tengahY, skala
            );

            gambarObjek(
                g2, titikHasil,
                Color.RED, tengahX, tengahY, skala
            );

            g2.setColor(Color.BLUE);
            g2.drawString("Biru: Objek Awal", 15, 20);

            g2.setColor(Color.RED);
            g2.drawString("Merah: Hasil Transformasi", 15, 40);
        }

        private void gambarObjek(
            Graphics2D g2,
            double[][] titik,
            Color warna,
            int cx,
            int cy,
            int skala
        ) {

            if (titik == null) return;

            Path2D bentuk = new Path2D.Double();

            bentuk.moveTo(
                cx + titik[0][0] * skala,
                cy - titik[1][0] * skala
            );

            for (int i = 1; i < titik[0].length; i++) {

                bentuk.lineTo(
                    cx + titik[0][i] * skala,
                    cy - titik[1][i] * skala
                );
            }

            bentuk.closePath();

            g2.setColor(warna);
            g2.setStroke(new BasicStroke(2.5f));
            g2.draw(bentuk);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimulatorTransformasi2D().setVisible(true);
        });
    }
}
