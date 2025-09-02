import java.util.*;

public class HillCipher {
    private static int[][] keyMatrix, inverseKeyMatrix;
    private static int keySize;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Input keyword
        System.out.print("Enter keyword (4 letters = 2x2): ");
        String keyword = sc.nextLine().toUpperCase().replaceAll("[^A-Z]", "");

        if (keyword.length() == 4) keySize = 2;
        else { System.out.println("❌ Only 4-letter keywords (2x2) supported here."); return; }

        keyMatrix = generateKeyMatrix(keyword, keySize);

        // Check invertibility
        if (!isInvertible(keyMatrix, keySize)) {
            System.out.println("❌ The key '" + keyword + "' produces a non-invertible matrix. Try another keyword.");
            return;
        }

        System.out.println("\nKey Matrix:"); printMatrix(keyMatrix);

        // Input plaintext
        System.out.print("\nEnter plaintext: ");
        String plaintext = sc.nextLine().toUpperCase().replaceAll("[^A-Z]", "");
        String preparedText = preparePlainText(plaintext);
        System.out.println("\nPrepared Plaintext: " + preparedText);

        // Encrypt
        String ciphertext = encrypt(preparedText);
        System.out.println("\nCiphertext: " + ciphertext);

        // Inverse Key
        inverseKeyMatrix = findInverseKeyMatrix(keyMatrix, keySize);
        System.out.println("\nInverse Key Matrix:"); printMatrix(inverseKeyMatrix);

        // Decrypt
        System.out.println("\n-------------Decryption-------------");
        String decrypted = decrypt(ciphertext);
        System.out.println("\nDecrypted Text: " + decrypted);
    }

    // Generate key matrix
    private static int[][] generateKeyMatrix(String keyword, int size) {
        int[][] matrix = new int[size][size];
        int k = 0;
        for (int i=0;i<size;i++) for (int j=0;j<size;j++)
            matrix[i][j] = keyword.charAt(k++) - 'A';
        return matrix;
    }

    // Check if matrix is invertible mod 26
    private static boolean isInvertible(int[][] matrix, int n) {
        int det = (matrix[0][0]*matrix[1][1] - matrix[0][1]*matrix[1][0]) % 26;
        if (det < 0) det += 26;
        return gcd(det, 26) == 1;
    }

    private static int gcd(int a, int b) { return b==0 ? a : gcd(b, a%b); }

    // Prepare plaintext
    private static String preparePlainText(String text) {
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() % keySize != 0) sb.append('X');
        return sb.toString();
    }

    // Encrypt
    private static String encrypt(String text) {
        StringBuilder cipher = new StringBuilder();
        for (int i=0;i<text.length();i+=keySize) {
            int[] block = new int[keySize];
            for (int j=0;j<keySize;j++) block[j] = text.charAt(i+j)-'A';

            System.out.println("\nPlaintext vector: " + Arrays.toString(block));
            int[] result = multiplyMatrixVector(keyMatrix, block);
            System.out.println("Cipher vector:    " + Arrays.toString(result));

            for (int val:result) cipher.append((char)(val+'A'));
        }
        return cipher.toString();
    }

    // Decrypt
    private static String decrypt(String text) {
        StringBuilder plain = new StringBuilder();
        for (int i=0;i<text.length();i+=keySize) {
            int[] block = new int[keySize];
            for (int j=0;j<keySize;j++) block[j] = text.charAt(i+j)-'A';

            System.out.println("\nCiphertext vector: " + Arrays.toString(block));
            int[] result = multiplyMatrixVector(inverseKeyMatrix, block);
            System.out.println("Plain vector:      " + Arrays.toString(result));

            for (int val:result) plain.append((char)(val+'A'));
        }
        return plain.toString();
    }

    // Multiply matrix × vector (mod 26)
    private static int[] multiplyMatrixVector(int[][] matrix, int[] vector) {
        int[] result = new int[keySize];
        for (int i=0;i<keySize;i++) {
            for (int j=0;j<keySize;j++) result[i]+=matrix[i][j]*vector[j];
            result[i] = (result[i]%26+26)%26;
        }
        return result;
    }

    // Modular inverse
    private static int modInverse(int a, int m) {
        a %= m; for (int x=1;x<m;x++) if ((a*x)%m==1) return x;
        return -1;
    }

    // Find inverse matrix (2x2 only)
    private static int[][] findInverseKeyMatrix(int[][] m, int n) {
        int det = (m[0][0]*m[1][1]-m[0][1]*m[1][0])%26;
        if (det<0) det+=26;
        int invDet = modInverse(det,26);

        int[][] inv = {{m[1][1],-m[0][1]},{-m[1][0],m[0][0]}};
        for (int i=0;i<2;i++) for (int j=0;j<2;j++) {
            inv[i][j]=(inv[i][j]*invDet)%26; if(inv[i][j]<0) inv[i][j]+=26;
        }
        return inv;
    }

    // Print matrix
    private static void printMatrix(int[][] matrix) {
        for (int[] row:matrix) {
            for (int val:row) System.out.print(val+" ");
            System.out.println();
        }
    }
}