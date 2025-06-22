import java.util.ArrayList;
import java.util.List;
import de.fhpotsdam.unfolding.data.Feature;
import de.fhpotsdam.unfolding.data.GeoJSONReader;
import de.fhpotsdam.unfolding.data.PointFeature;
import processing.core.PApplet;
import processing.data.XML;

public class ParseFeed {

    public static List<PointFeature> parseEarthquake(PApplet p, String fileName) {
        List<PointFeature> features = new ArrayList<>();
        XML rss = p.loadXML(fileName);
        XML[] entries = rss.getChildren("entry");

        for (XML entry : entries) {
            String title = entry.getChild("title").getContent();
            XML point = entry.getChild("georss:point");
            if (point != null) {
                String[] coords = point.getContent().split(" ");
                float lat = Float.parseFloat(coords[0]);
                float lon = Float.parseFloat(coords[1]);
                PointFeature feature = new PointFeature(new de.fhpotsdam.unfolding.geo.Location(lat, lon));
                feature.putProperty("title", title);
                float mag = Float.parseFloat(title.split(" ")[1]);
                feature.putProperty("magnitude", mag);
                features.add(feature);
            }
        }
        return features;
    }
}
