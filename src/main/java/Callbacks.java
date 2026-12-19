public interface Callbacks {
    public void setPoint(int i, boolean branch);
    public void setLight(int i, boolean on);
    public void setSpeed(int trackId, int speed);
    public void setSignal(int trackId, int signalI, boolean[] color);
    public void setGate(int i, boolean close);
    public void ringBell(boolean on);
    public void muteBell(boolean mute);
}
