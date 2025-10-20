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
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     *
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException {
        // Build the URL
        String url = "https://dog.ceo/api/breed/" + breed + "/list";
        Request request = new Request.Builder().url(url).build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                // Parse the JSON
                String responseBody = response.body().string();
                // Use a JSON library to parse, but we don't have one specified? We can use Jackson, Gson, or the built-in JSONObject?
                // Since we are not provided with a JSON library, and the lab examples used JSONObject, let's assume we can use JSONObject.
                // However, note: the lab might have used a different approach. We'll use the following:

                // Parse the JSON string
                JSONObject jsonResponse = new JSONObject(responseBody);
                String status = jsonResponse.getString("status");
                if ("success".equals(status)) {
                    JSONArray message = jsonResponse.getJSONArray("message");
                    List<String> subBreeds = new ArrayList<>();
                    for (int i = 0; i < message.length(); i++) {
                        subBreeds.add(message.getString(i));
                    }
                    return subBreeds;
                } else {
                    throw new BreedNotFoundException(breed);
                }
            } else {
                throw new BreedNotFoundException(breed);
            }
        } catch (IOException e) {
            throw new BreedNotFoundException(breed, e);
        }
    }
}