package dogapi;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        String breed = "hound";
        BreedFetcher breedFetcher = new CachingBreedFetcher(new BreedFetcherForLocalTesting());
        int result = getNumberOfSubBreeds(breed, breedFetcher);
        System.out.println(breed + " has " + result + " sub breeds");

        breed = "cat";
        result = getNumberOfSubBreeds(breed, breedFetcher);
        System.out.println(breed + " has " + result + " sub breeds");
    }

    /**
     * Return the number of sub breeds that the given dog breed has according to the
     * provided fetcher.
     *
     * @param breed        the name of the dog breed
     * @param breedFetcher the breedFetcher to use
     * @return the number of sub breeds. Zero should be returned if there are no sub breeds
     * returned by the fetcher
     */
    public static int getNumberOfSubBreeds(String breed, BreedFetcher breedFetcher) {
        try {
            // Step 1: Ask the fetcher for the list of sub-breeds for this breed.
            List<String> subBreeds = breedFetcher.getSubBreeds(breed);

            // Step 2: Return how many sub-breeds the list contains (0 if none).
            return subBreeds.size();

        } catch (BreedFetcher.BreedNotFoundException e) {
            // Step 3: If the breed doesn’t exist, return 0 as per specification.
            return 0;
        }
    }
}
