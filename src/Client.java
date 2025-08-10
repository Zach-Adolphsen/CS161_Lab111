
/**
 *
 * @author Zachary Adolphsen
 * @version April 26, 2024
 */
import java.util.Scanner;
import java.io.File;
import java.io.PrintWriter;
import java.io.FileOutputStream;
import java.io.FileNotFoundException;
import java.util.Random;
import java.util.Arrays;

public class Client {

    /**
     *
     * @param args
     * @throws FileNotFoundException
     */
    public static void main(String[] args) throws FileNotFoundException {
        Scanner scan = new Scanner(System.in);

        System.out.println("Enter a Integer(this is going to be the seed): ");
        int seed = scan.nextInt();
        System.out.println("Enter an Integer: ");
        int size = scan.nextInt();

        long completeStartTime = System.currentTimeMillis();
        //generateData
        long startTime = System.currentTimeMillis();
        File ogFile = generateDataFile(seed, size);
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        System.out.println("Time to write " + size + " integers = " + totalTime + "msec");

        int blocks = 10;
        //splitFile
        startTime = System.currentTimeMillis();
        File[] splitdata = splitDataFile(ogFile, size, blocks);
        endTime = System.currentTimeMillis();
        totalTime = endTime - startTime;
        System.out.println("Time to split into 10 blocks = " + totalTime + "msec");

        int blockSize = size / blocks;
        //sortBlocks
        startTime = System.currentTimeMillis();
        File[] sortedBlocks = sortDataBlocks(splitdata, blockSize);
        endTime = System.currentTimeMillis();
        totalTime = endTime - startTime;
        System.out.println("Time to sort blocks = " + totalTime + "msec");

        //mergeBlocks
        startTime = System.currentTimeMillis();
        File mergedData = mergeBlocks(sortedBlocks, size);
        endTime = System.currentTimeMillis();
        totalTime = endTime - startTime;
        System.out.println("Time to merge sorted blocks = " + totalTime + "msec");
        
        long completeEndTime = System.currentTimeMillis();
        long completeTotalTime = completeEndTime - completeStartTime;
        System.out.println("Time to run the whole program = " + completeTotalTime + "msec");
        
        System.out.println("isSorted result: " + isSorted(mergedData));
        
        

    }

    /**
     * 
     * @param seed
     * @param size
     * @return 
     */
    public static File generateDataFile(long seed, long size) {
        Random rand = new Random(seed);
        try {
            File file = new File("C:\\Users\\zlado\\OneDrive - North Dakota University System\\Spring 2024\\CSCI 161\\data\\data.txt");
            FileOutputStream fos = new FileOutputStream(file, false);
            PrintWriter pw = new PrintWriter(fos);
            for (int i = 0; i < size; i++) {
                pw.println(rand.nextInt());
            }
            pw.close();
            return file;
        } catch (FileNotFoundException fnfe) {
            System.out.println("File Not Found");
            return null;
        }

    }

    /**
     * 
     * @param file
     * @param N
     * @param blocks
     * @return
     * @throws FileNotFoundException 
     */
    public static File[] splitDataFile(File file, int N, int blocks) throws FileNotFoundException {

        File[] files = new File[blocks];
        Scanner scan = new Scanner(file);
        for (int i = 0; i < blocks; i++) {
            String path = "C:\\Users\\zlado\\OneDrive - North Dakota University System\\Spring 2024\\CSCI 161\\data\\block" + (i + 1) + ".txt";
            File block = new File(path);
            FileOutputStream fos = new FileOutputStream(block);
            PrintWriter pw = new PrintWriter(fos);
            for (int j = 0; j < (N / blocks); j++) {
                if (scan.hasNext()) {
                    pw.println(scan.nextLine());
                }
            }
            pw.close();
            files[i] = block;
        }
        return files;
    }

    /**
     * 
     * @param unsorted
     * @param blockSize
     * @return
     * @throws FileNotFoundException 
     */
    public static File[] sortDataBlocks(File[] unsorted, int blockSize) throws FileNotFoundException {

        File[] sorted = new File[unsorted.length];
        for (int i = 0; i < unsorted.length; i++) {
            File f = new File("C:\\Users\\zlado\\OneDrive - North Dakota University System\\Spring 2024\\CSCI 161\\data\\sortedBlock" + (i + 1) + ".txt");
            Scanner scan = new Scanner(unsorted[i]);
            Integer[] arr = new Integer[blockSize];
            int index = 0;
            while (scan.hasNext()) {
                arr[index++] = scan.nextInt();
            }
            mergeSort(arr, new IntComparator());
            FileOutputStream fos = new FileOutputStream(f);
            PrintWriter pw = new PrintWriter(fos);
            for (Integer num : arr) {
                pw.println(num);
            }
            pw.close();
            sorted[i] = f;
        }
        return sorted;
    }

    /**
     * 
     * @param sorted
     * @param N
     * @return
     * @throws FileNotFoundException 
     */
    public static File mergeBlocks(File[] sorted, int N) throws FileNotFoundException {

        Scanner[] scanArr = new Scanner[sorted.length];
        for (int i = 0; i < scanArr.length; i++) {
            scanArr[i] = new Scanner(sorted[i]);
        }

        int[] minVal = new int[scanArr.length];
        for (int i = 0; i < minVal.length; i++) {
            minVal[i] = scanArr[i].nextInt();
        }

        File f = new File("C:\\Users\\zlado\\OneDrive - North Dakota University System\\Spring 2024\\CSCI 161\\data\\sortedData.txt");
        FileOutputStream fos = new FileOutputStream(f);
        PrintWriter pw = new PrintWriter(fos);
        for (int j = 0; j < N; j++) {
            int index = 0;
            for (int i = 1; i < minVal.length; i++) {
                if (minVal[index] > minVal[i]) {
                    index = i;
                }
            }
            pw.println(minVal[index]);

            //replace old value with next value
            if (scanArr[index].hasNextInt()) {
                minVal[index] = scanArr[index].nextInt();
            } else {
                minVal[index] = Integer.MAX_VALUE;
            }

        }
        pw.close();
        return f;
    }

    /**
     * 
     * @param file
     * @return
     * @throws FileNotFoundException 
     */
    public static boolean isSorted(File file) throws FileNotFoundException{
        
        Scanner scanArr = new Scanner(file);
        
        while(!scanArr.hasNext()){
            int element = scanArr.nextInt();
            int nextElement = scanArr.nextInt();
            if(element > nextElement){
                System.out.println("Faulty index: " + element);
                return false;
            }
        }
        
        return true;
        
    }

    /**
     * 
     * @param <E>
     * @param S
     * @param comp 
     */
    public static <E> void mergeSort(E[] S, Comparator<E> comp) {

        int n = S.length;

        if (n < 2) {
            return;
        }

        int mid = n / 2;
        E[] S1 = Arrays.copyOfRange(S, 0, mid);
        E[] S2 = Arrays.copyOfRange(S, mid, n);

        mergeSort(S1, comp);
        mergeSort(S2, comp);

        merge(S1, S2, S, comp);

    }

    /**
     * 
     * @param <E>
     * @param S1
     * @param S2
     * @param S
     * @param comp 
     */
    public static <E> void merge(E[] S1, E[] S2, E[] S, Comparator<E> comp) {
        int i = 0, j = 0;

        while (i + j < S.length) {
            if (j == S2.length || (i < S1.length && comp.compare(S1[i], S2[j]) < 0)) {
                S[i + j] = S1[i++];
            } else {
                S[i + j] = S2[j++];
            }
        }
    }
}
