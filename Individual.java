import java.util.ArrayList;
import java.util.Random;

/**
 * Individual class
 */
public class Individual {

    /**
     * Chromosome stores the individual's genetic data as an ArrayList of characters
     * Each character represents a gene
     */
    ArrayList<Character> chromosome;

    /**
     * Inital constructor to generate initial population members
     * @param c_0 The initial chromosome size
     * @param num_letters The number of letters available to choose from
     * @param rng seed for the random number generator 
     */
    public Individual(int c_0, int num_letters, Random rng) {
        this.chromosome = new ArrayList<Character>(c_0);
        for(int i = 0; i < c_0; i++) {
            chromosome.add(randomLetter(num_letters, rng));
        }
    }

    /**
     * Second constructor to create parents and offspring chromosomes
     * @param parent1 The first parent chromosome
     * @param parent2 The second parent chromosome
     * @param c_max The maximum chromosome size
     * @param m chances per round of mutation in each gene
     * @param num_letters number of letters available to choose from
     * @param rng seed for the random number generator 
     */
    public Individual(Individual parent1, Individual parent2, int c_max, float m, int num_letters, Random rng) { 
        
        //new chromosome ArrayList 
        this.chromosome = new ArrayList<Character>();

        //initial variables
        int bound1 = parent1.chromosome.size();
        int bound2 = parent2.chromosome.size();
        int prefixLength = rng.nextInt(bound1 - 1) + 1;
        int suffixLength = rng.nextInt(bound2 - 1) + 1;

        //prefix and suffix indexes 
        int index = parent2.chromosome.size() - suffixLength; //get the index that is the start of parent2's end 
        ArrayList<Character> prefix = new ArrayList<Character>(parent1.chromosome.subList(0, prefixLength)); //splice parent1 according to the prefix length and get the start of parent 1
        ArrayList<Character> suffix = new ArrayList<Character>(parent2.chromosome.subList(index, parent2.chromosome.size())); //sploce parent2 by the index as to get the end of parent2

        //Concatenate the two arrays into one array
        this.chromosome.addAll(prefix);
        this.chromosome.addAll(suffix);

        //Check if chromosome exeeds the maximum and trims to allowed index length if it does 
        if (this.chromosome.size() > c_max) {
            this.chromosome.subList(0, c_max);
        }

        //Mutation
        for (int i = 0; i < this.chromosome.size(); i++) {
            boolean mutateGene = doesMutate(m, rng);
            if (mutateGene) {
                char newGene = randomLetter(num_letters, rng);
                this.chromosome.set(i, newGene);
            }
            else {
                continue;
            }
        }
    }

    /**
     * Provided method to choose a letter at random, in the range from A to the number of states indicated
     * @param num_letters The number of letters available to choose from (number of possible states)
     * @param rng The random number generator being used for the current run
     * @return The letter as a Character
     */
    private Character randomLetter(int num_letters, Random rng) {
        return Character.valueOf((char)(65 + rng.nextInt(num_letters)));
    }

    /**
     * Provided method to determine whether a given gene will mutate based on the parameter ***m***
     * @param m the mutation rate
     * @param rng The random number generator being used for the current run
     * @return true if a number randomly chosen between 0 and 1 is less than ***m***, else false
     */
    private Boolean doesMutate(float m, Random rng) {
        float randomNum = rng.nextInt(100) / 100f;
        return randomNum < m;
    }

    /**
     * Expresses the individual's chromosome as a String, for display purposes
     * @return The chromosome as a String
     */
    public String toString() {
        StringBuilder builder = new StringBuilder(chromosome.size());
        for(Character ch: chromosome) {
            builder.append(ch);
        }
        return builder.toString();
    }

    /**
     * Calculates the fitness level of each chromosome 
     * @return fitness score of the Individual 
     */
    public int getFitness() {
        int fitness = 0;
        int higherValue = chromosome.size() - 1;
        int lowerValue = 0;

        while (lowerValue < higherValue) {

            //Compares the gene with its mirror partner
            if (chromosome.get(lowerValue).equals(chromosome.get(higherValue))) {
                fitness++;
            }
            else {
                fitness--;
            }

            //Compares the gene with its preceding gene 
            if (lowerValue > 0 && chromosome.get(lowerValue).equals(chromosome.get(lowerValue + 1))) {
                fitness--;
            }
            if (higherValue < chromosome.size() && chromosome.get(higherValue).equals(chromosome.get(higherValue - 1))) {
                fitness--;
            }

            lowerValue++;
            higherValue--;
        }
        // If there is an odd number of genes and they meet in the middle:
        if (lowerValue == higherValue) {
            fitness++;
        }
        return fitness;
    }

    /**
     * Main method
     * @param args array of arguments
     */
    public static void main(String[] args) {
        // This code will set a random seed when you're testing Individual (i.e., running it without GA_Simulation)
        Random rng = new Random(System.currentTimeMillis());

        // You can pass rng, as defined above, to your constructors.
        Individual parent1 = new Individual(8, 4, rng);
        Individual parent2 = new Individual(8, 4, rng);
        Individual i = new Individual(parent1, parent2, 14, 0.02f, 7, rng);
        System.out.println(i);
        System.out.println("Individual's Fitness Score: "+ i.getFitness());
    }

}
