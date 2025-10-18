package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {

    // Create a single OkHttpClient instance (recommended best practice).
    // OkHttpClient handles connection pooling efficiently, so it’s good to reuse it.
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     *
     * Example endpoint:
     *   https://dog.ceo/api/breed/hound/list
     *
     * Example response:
     *   { "message": ["afghan", "basset"], "status": "success" }
     *
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        // Step 1: Convert the breed name to lowercase (API expects lowercase) and form the request URL.
        String url = "https://dog.ceo/api/breed/" + breed.toLowerCase() + "/list";

        // Step 2: Build an HTTP GET request object using OkHttp’s Request.Builder.
        // This simply says “we want to GET the content from this URL.”
        Request request = new Request.Builder()
                .url(url)   // set the API URL we just built
                .build();   // finalize the Request object

        // Step 3: Use try-with-resources to execute the request.
        // try-with-resources ensures that response.close() is automatically called after we're done.
        try (Response response = client.newCall(request).execute()) {

            // Step 4: Check if the response is successful (HTTP 200 OK) and has a valid body.
            // If the API request fails or returns 404, this will trigger our custom exception.
            if (!response.isSuccessful() || response.body() == null) {
                throw new BreedNotFoundException(breed);
            }

            // Step 5: Read the body of the response into a string (the raw JSON text).
            String responseBody = response.body().string();

            // Step 6: Parse the raw JSON text into a JSONObject for structured access.
            JSONObject json = new JSONObject(responseBody);

            // Step 7:  Check the API’s “status” field.
            // If it's not "success", the breed doesn’t exist or the API returned an error.
            if (!json.getString("status").equals("success")) {
                throw new BreedNotFoundException(breed);
            }

            // Step 8: Retrieve the array of sub-breeds from the "message" field.
            JSONArray messageArray = json.getJSONArray("message");

            // Step 9: Create a Java list to store the sub-breed names.
            List<String> subBreeds = new ArrayList<>();

            // Step 10: Loop through the JSON array and add each sub-breed string to our list.
            for (int i = 0; i < messageArray.length(); i++) {
                subBreeds.add(messageArray.getString(i));
            }

            // Step 11: Return the list of sub-breeds.
            // This could be empty if the breed exists but has no sub-breeds.
            return subBreeds;

        } catch (IOException | RuntimeException e) {
            // Step 12: If *any* exception occurs — network failure, invalid JSON, etc. —
            // we throw a BreedNotFoundException to follow the interface contract.
            throw new BreedNotFoundException(breed);
        }
    }
}
