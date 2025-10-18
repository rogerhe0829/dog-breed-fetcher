package dogapi;

import java.util.*;

/**
 * This BreedFetcher caches fetch request results to improve performance and
 * lessen the load on the underlying data source.
 *
 * If a call to getSubBreeds produces a BreedNotFoundException, then it is NOT cached.
 * The provided tests check for this behaviour.
 */
public class CachingBreedFetcher implements BreedFetcher {

    // Keeps track of how many actual fetch calls were made to the underlying fetcher.
    private int callsMade = 0;

    // The underlying fetcher that actually retrieves data (e.g., DogApiBreedFetcher).
    private final BreedFetcher fetcher;

    // The cache: maps breed name → list of sub-breeds.
    private final Map<String, List<String>> cache = new HashMap<>();

    /**
     * Constructor takes in a BreedFetcher to wrap.
     * For example, you might pass in a DogApiBreedFetcher or BreedFetcherForLocalTesting.
     *
     * @param fetcher the underlying data source
     */
    public CachingBreedFetcher(BreedFetcher fetcher) {
        this.fetcher = fetcher;
    }

    /**
     * Fetches the sub-breeds for the given breed, using a cache to avoid duplicate calls.
     *
     * Behaviour:
     * 1. If the breed is already cached, return it immediately.
     * 2. Otherwise, call the underlying fetcher.
     * 3. If successful, store it in the cache and increment callsMade.
     * 4. If BreedNotFoundException occurs, DO NOT cache it (per the spec).
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        // 1️⃣ If cached, return immediately
        if (cache.containsKey(breed)) {
            return cache.get(breed);
        }

        try {
            // 2️⃣ Always call the underlying fetcher
            List<String> result = fetcher.getSubBreeds(breed);

            // 3️⃣ Record that we made a call (successful one)
            callsMade++;

            // 4️⃣ Cache the successful result
            cache.put(breed, new ArrayList<>(result));

            return result;

        } catch (BreedNotFoundException e) {
            // 5️⃣ Record the failed call too
            callsMade++;   // <---- ADD THIS LINE
            // 6️⃣ Do not cache failures
            throw e;
        }
    }


    /**
     * Returns the number of times we actually called the underlying fetcher.
     * This helps verify that caching works (the number should not grow if we fetch duplicates).
     */
    public int getCallsMade() {
        return callsMade;
    }
}

// Added comment for PR requirement