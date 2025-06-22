import java.util.ArrayList;
import java.util.List;
import processing.core.PApplet;
import de.fhpotsdam.unfolding.UnfoldingMap;
import de.fhpotsdam.unfolding.marker.SimplePointMarker;
import de.fhpotsdam.unfolding.data.PointFeature;
import de.fhpotsdam.unfolding.utils.MapUtils;

public class EarthquakeClient extends PApplet {
    private UnfoldingMap map;
    private List<SimplePointMarker> markers;

    public void setup() {
        size(950, 600, OPENGL);
        map = new UnfoldingMap(this);
        MapUtils.createDefaultEventDispatcher(this, map);
        markers = new ArrayList<>();
        loadEarthquakeData();
    }

    private void loadEarthquakeData() {
        List<PointFeature> earthquakes = ParseFeed.parseEarthquake(this,
            "https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/2.5_week.atom");
        for (PointFeature eq : earthquakes) {
            SimplePointMarker marker = createMarker(eq);
            markers.add(marker);
            map.addMarkers(marker);
        }
    }

    private SimplePointMarker createMarker(PointFeature feature) {
        SimplePointMarker marker = new SimplePointMarker(feature.getLocation());
        float magnitude = (float) feature.getProperty("magnitude");
        if (magnitude >= 5.0) {
            marker.setColor(color(255, 0, 0));
            marker.setRadius(15);
        } else if (magnitude >= 3.0) {
            marker.setColor(color(255, 255, 0));
            marker.setRadius(10);
        } else {
            marker.setColor(color(0, 0, 255));
            marker.setRadius(5);
        }
        return marker;
    }

    public void draw() {
        background(200);
        map.draw();
    }

    public static void main(String[] args) {
        PApplet.main(new String[]{"EarthquakeClient"});
    }
}
