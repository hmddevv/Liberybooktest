import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Nhap so thu nhat: ");
        double soThuNhat = scanner.nextDouble();

        System.out.print("Nhap so thu hai: ");
        double soThuHai = scanner.nextDouble();

        double ketQua = soThuNhat * soThuHai;

        System.out.println("Ket qua: " + soThuNhat + " * " + soThuHai + " = " + ketQua);

        scanner.close();
    }
}
