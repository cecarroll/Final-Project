

import java.util.Scanner;

public interface HasMenu{ 
    // One shared reader: a new Scanner per prompt drops buffered input when stdin is piped.
    Scanner INPUT = new Scanner(System.in);

    public void start();
    public String menu();

}