/**
 *
 * @author Zachary Adolphsen
 * @version April 26, 2024
 * 
 */

public class IntComparator implements Comparator<Integer> {
    
    public int compare(Integer a, Integer b){
        
        
        if(a < b)
            return -1;
        if(a == b)
            return 0;
        else
            return 1;
        
    }// END OF COMPARE

}