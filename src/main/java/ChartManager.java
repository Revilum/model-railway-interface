
import java.util.HashMap;
import java.util.Map;

import kieler_gen.Controller;
import obj.Contact;
import obj.Railway;

public class ChartManager {
    private Controller chart;
    private Callbacks callbacks;

    private boolean[][][] oldSignals;
    private boolean[] oldPoints;
    private boolean[] oldLights;
    private int[] oldTrackSpeeds;
    private boolean[] oldCloseGates;
    private boolean oldRingBell;
    private boolean oldmuteBell;
    private double lastTickTime = 0.0;

    private HashMap<String, Integer> trackToIndexMap = new HashMap<>();

    public ChartManager(Callbacks callbacks, Railway railway) {
        for (int i = 0; i < railway.tracks.length; ++i) {
            this.trackToIndexMap.putIfAbsent(railway.tracks[i], i);
        }

        this.callbacks = callbacks;

        this.chart = new Controller(false);
        this.chart.reset(); // generate output arrays in chart

        this.oldSignals = chart.signals;
        this.oldPoints = chart.points;
        this.oldLights = chart.lights;
        this.oldTrackSpeeds = chart.trackSpeeds;
        this.oldCloseGates = chart.closeGates;
        this.oldRingBell = chart.ringBell;
        this.oldmuteBell = chart.muteBell;

        this.chart.reset(); // new array references
    }

    public ChartManager(Callbacks callbacks, Railway railway, HashMap<String, Contact[]> contactsSet) {
        this(callbacks, railway);
        this.setContacts(contactsSet);
    }

    public void setContacts(HashMap<String, Contact[]> contactsMap) {
        for (Map.Entry<String, Contact[]> entry : contactsMap.entrySet()) {
            Integer trackIndex = trackToIndexMap.get(entry.getKey());
            if (trackIndex == null) { // Track has no contacts
                continue;
            }
            int trackI = trackIndex;
            Contact[] contacts = entry.getValue();

            for (Contact contact : contacts) {
                if (contact != null) {
                    this.chart.contacts[trackI][contact.number][0] = contact.type;
                    this.chart.contacts[trackI][contact.number][1] = contact.count;
                }
            }
        }
    }

    public void reset() {
        this.chart.reset();
        this.lastTickTime = 0.0;
    }

    public int tick() {
        double currentTime = System.nanoTime();
        if (this.lastTickTime == 0) {
            this.lastTickTime = currentTime;
        }

        chart.deltaT = (currentTime - this.lastTickTime) * 1e-6;

        this.chart.tick();

        // store old output so we can only send the changes to the rpies.
        for (int i = 0; i < this.chart.points.length; ++i) {
            boolean point = this.chart.points[i];
            if (point != oldPoints[i]) {
                callbacks.setPoint(i, point);
                this.oldPoints[i] = point;
            }
        }

        for (int i = 0; i < this.chart.lights.length; ++i) {
            boolean light = this.chart.lights[i];
            if (light != oldLights[i]) {
                this.callbacks.setLight(i, light);
                oldLights[i] = light;
            }
        }

        for (int i = 0; i < this.chart.trackSpeeds.length; ++i) {
            int speed = this.chart.trackSpeeds[i];
            if (speed != oldTrackSpeeds[i]) {
                this.callbacks.setSpeed(i, speed);
                this.oldTrackSpeeds[i] = this.chart.trackSpeeds[i];
            }
        }

        for (int i = 0; i < this.chart.signals.length; ++i) {
            boolean[][] trackSignals = this.chart.signals[i];
            for (int j = 0; j < trackSignals.length; ++j) {
                // if signal actually exists and the color has changed
                if (trackSignals[j] != null && !eqColours(trackSignals[j], this.oldSignals[i][j])) {
                    this.callbacks.setSignal(i, j, trackSignals[j]);
                    this.oldSignals[i][j] = trackSignals[j].clone();
                }
            }
        }

        for (int i = 0; i < this.chart.closeGates.length; ++i) {
            boolean close = this.chart.closeGates[i];
            if (close != this.oldCloseGates[i]) {
                this.callbacks.setGate(i, close);
                this.oldCloseGates[i] = close;
            }
        }

        if (this.chart.muteBell != this.oldmuteBell) {
            this.callbacks.muteBell(this.chart.muteBell);
            this.oldmuteBell = this.chart.muteBell;
        }

        if (this.chart.ringBell != this.oldRingBell) {
            this.callbacks.ringBell(this.chart.ringBell);
        }

        this.lastTickTime = System.nanoTime();

        return (int) chart.sleepT;
    }

    public boolean isTerminated() {
        return this.chart.isTerminated();
    }

    private static boolean eqColours(boolean[] c1, boolean[] c2) {
        return c1[0] == c2[0] && c1[1] == c2[1] && c1[2] == c2[2];
    }
}
