import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;

/**
 * Class that runs the Simulation 
 */
public class GA_Simulation {

  ArrayList<Individual> population;
  
  /**
   * 
   */
  public static Random rng;

  private int n; 
  private int k; 
  private int r; 
  private int roundNumber = 0; 
  private int c_0; 
  private int c_max; 
  private float m; 
  private int g; 

  /** 
  * Constructor that creates the simulation using the parameters outlined in the main method
  * @param n number of individuals in each generation
  * @param k number of winners in each generation 
  * @param r number of rounds for the simulation to run
  * @param c_0 initial chromosome size
  * @param c_max maximum chromosome size 
  * @param m chance of mutation in each gene
  * @param g number of states possible per gene
  */
  public GA_Simulation(int n, int k, int r, int c_0, int c_max, float m, int g) {
    this.population = new ArrayList<>(); 
    this.n = n;
    this.k = k;
    this.r = r;
    this.c_0 = c_0;
    this.c_max = c_max;
    this.m = m;
    this.g = g;
  }

  /**
   * Initializes the population using the n amount of individuals in the generation 
   * @param rng seed for the random number generator 
   */
  private void init(Random rng) {
    for(int i = 0; i <= n; i++) {
      Individual pop = new Individual(c_0, g, rng);
      population.add(pop);
    }
  }

  /** Provided method that prints out summary statistics for a given
   * generation, based on the information provided
   * @param roundNumber: Which round of evolution are we on, from 0 to n
   * @param bestFitness: Fitness of top-ranked (most fit) individual
   * @param kthFitness: Fitness of kth-ranked individual
   * @param leastFitness: Fitness of lowest-ranked (least fit) individual
   * @param best: Individual with highest fitness
   * @return: Nothing, prints statistics to standard out
   */
  private void printGenInfo(int roundNumber, int bestFitness, int kthFitness, int leastFitness, Individual best) {
    System.out.println("Round " + roundNumber + ":");
    System.out.println("Best fitness: " + bestFitness);
    System.out.println("k-th (" + k + ") fitness: " + kthFitness);
    System.out.println("Least fit: " + leastFitness);
    System.out.println("Best chromosome: " + best);
    System.out.println(); // blank line to match the example format
  }

  /**
   * Evolves a generation using two randomly selected parents 
   * @param rng seed for the random number generator 
   */
  public void evolve(Random rng) {
    //Makes a new ArrayList of all the top k 
    ArrayList<Individual> topK = new ArrayList<Individual>(population.subList(0, k));
    //Loop to make a new generation
    for (int i = 0; i <= n; i++) {
      //Randomly select two parents
      Individual parent1 = topK.get(rng.nextInt(k));
      Individual parent2 = topK.get(rng.nextInt(k));
      //Create a Individual from these parents

      Individual children = new Individual(parent1, parent2, c_max, m, g, rng);

      //Add the children to the population 
      population.add(children);
    }
  }

  /** Provided method that sorts population by fitness score, best first
   * @param pop: ArrayList of Individuals in the current generation
   */
  public void rankPopulation(ArrayList<Individual> pop) {
    // sort population by fitness
    Comparator<Individual> ranker = new Comparator<>() {
      // this order will sort higher scores at the front
      public int compare(Individual c1, Individual c2) {
        return (int)Math.signum(c2.getFitness()-c1.getFitness());
      }
    };
    pop.sort(ranker);
  }

  /**
   * Print out statistics of the generation
   */
  public void describeGeneration() {
    //Fittest individual
    Individual best = this.population.get(0);
    int bestFit = best.getFitness();

    //Kth individual
    int kthFit = this.population.get(k).getFitness();

    //Worst individual
    Individual worst = this.population.get(population.size() - 1);
    int worstFit = worst.getFitness();

    //Calling printGenInfo
    printGenInfo(roundNumber, bestFit, kthFit, worstFit, best);
  }

  /**
   * Runs the simulation of the population  
   */
  public void run() {
    //Initialize population
    init(rng);
    roundNumber = 1;

    rankPopulation(population);

    describeGeneration();

    //Runs the simulation 
    for(int i = 0; i < r - 1; i++) {
      roundNumber++;
      evolve(rng);
      rankPopulation(population);
      describeGeneration();
    }
  }
  
  /**
   * Main method; runs the simulation
   * @param args array of arguments 
   */
  public static void main(String[] args) {

    long seed = System.currentTimeMillis(); // default
    if (args.length > 0) {
      try {
        seed = Long.parseLong(args[0]);
      } catch (NumberFormatException e) {
        System.err.println("Seed wasn't passed so using current time.");
      }
    }
    rng = new Random(seed);

    GA_Simulation evolution = new GA_Simulation(20, 5, 20, 5, 5, 0.01f, 4);
    //GA_Simulation evolution = new GA_Simulation(50, 8, 7, 9, 9, 0.02f, 4);
    //GA_Simulation evolution = new GA_Simulation(100, 15, 20, 10, 10, 0.05f, 4);
    evolution.run();
  }
}