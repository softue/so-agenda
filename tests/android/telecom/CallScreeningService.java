package android.telecom;
public abstract class CallScreeningService {
    public static final int MODE_PRIVATE = 0;
    public long total;
    public long getLong(String key,long fallback) { assert key.equals("total"); return total; }
    public CallScreeningService edit() { return this; }
    public CallScreeningService putLong(String key,long value) { assert key.equals("total"); total = value; return this; }
    public void apply() {}
    public Boolean enabled;
    public CallResponse result;
    public abstract void onScreenCall(Call.Details details);
    public CallScreeningService getSharedPreferences(String name,int mode) { return this; }
    public boolean getBoolean(String key,boolean fallback) { return enabled == null ? fallback : enabled; }
    public void respondToCall(Call.Details details,CallResponse response) { result = response; }
    public static class CallResponse {
        public boolean blocked, rejected, hidden;
        public static class Builder {
            CallResponse r = new CallResponse();
            public Builder setDisallowCall(boolean v) { r.blocked = v; return this; }
            public Builder setRejectCall(boolean v) { r.rejected = v; return this; }
            public Builder setSkipNotification(boolean v) { r.hidden = v; return this; }
            public CallResponse build() { return r; }
        }
    }
}
