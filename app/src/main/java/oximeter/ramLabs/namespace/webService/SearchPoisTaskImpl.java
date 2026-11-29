package oximeter.ramLabs.namespace.webService;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import common.ramlabs.namespace.webService.GetBaseTask;
import common.ramlabs.namespace.webService.ResponseListener;
import oximeter.ramLabs.namespace.domain.PointOfInterest;

public class SearchPoisTaskImpl extends GetBaseTask<List<PointOfInterest>> {

    public SearchPoisTaskImpl(String searchStr, ResponseListener<List<PointOfInterest>> listener) {
        super();

        HashMap<String, String> params = new HashMap<>();
        params.put("searchStr", searchStr);

        this.methodName = "SearchPois";
        this.settedParams = params;
        this.listener = listener;
    }

    @Override
    protected List<PointOfInterest> parseResults(String response) {
        try {
            JSONObject jsonResponse = new JSONObject(response);

            if (jsonResponse.isNull("err")) {

                List<PointOfInterest> results = new ArrayList<>();
                JSONArray jsonPois = jsonResponse.getJSONArray("data");

                for (int i = 0; i < jsonPois.length(); i++) {
                    JSONObject jsonPoi = jsonPois.getJSONObject(i);

                    PointOfInterest poi = new PointOfInterest(jsonPoi.getString("Id"),
                            jsonPoi.getString("Name"),
                            Double.parseDouble(jsonPoi.getString("Latitude").replaceAll(",", ".")),
                            Double.parseDouble(jsonPoi.getString("Longitude").replaceAll(",", ".")),
                            (int)jsonPoi.getDouble("Altitude"),
                            jsonPoi.getInt("Type"));

                    results.add(poi);
                }

                return results;
            }

        } catch (JSONException e) {

        } catch (Exception e) {

        }

        return null;
    }
}
