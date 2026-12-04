package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.util.Base64;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class GameUpdates {
    static final String API = "https://api.github.com/repos/";
    static final int CATALOG_LIMIT = 33554432;
    static final String SPRITE_REPO = "infinitefusion/pif-downloadables";
    static final int TEXT_LIMIT = 524288;

    public interface Fetcher {
        String get(String str, int i) throws IOException;
    }

    private GameUpdates() {
    }

    public static final class Report {
        public final long checkedAt;
        public boolean gameKnown;
        public boolean spritesKnown;
        public String edition = "";
        public String root = "";
        public String installedVersion = "";
        public String installedRevision = "";
        public String latestVersion = "";
        public String latestRevision = "";
        public String gameStatus = "Not checked";
        public String gameDetail = "";
        public String spriteStatus = "Not checked";
        public String spriteDetail = "";
        public String spriteDate = "";

        Report(long j) {
            this.checkedAt = j;
        }

        public String text() {
            return "GAME\n" + this.gameStatus + "\nInstalled: " + display(this.installedVersion) + "\nLatest official release: " + display(this.latestVersion) + (this.latestRevision.isEmpty() ? "" : " · " + this.latestRevision.substring(0, 8)) + (this.gameDetail.isEmpty() ? "" : "\n" + this.gameDetail) + "\n\nSPRITE PACKS\n" + this.spriteStatus + (this.spriteDate.isEmpty() ? "" : "\nLatest announced pack: " + this.spriteDate) + (this.spriteDetail.isEmpty() ? "" : "\n" + this.spriteDetail) + "\n\nChecked " + new SimpleDateFormat("MMM d, yyyy · HH:mm", Locale.getDefault()).format(new Date(this.checkedAt));
        }

        private static String display(String str) {
            return str.isEmpty() ? "Unknown" : str;
        }

        String json() throws JSONException {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("checked", this.checkedAt);
            String[][] strArr = {new String[]{"edition", this.edition}, new String[]{"root", this.root}, new String[]{"installedVersion", this.installedVersion}, new String[]{"installedRevision", this.installedRevision}, new String[]{"latestVersion", this.latestVersion}, new String[]{"latestRevision", this.latestRevision}, new String[]{"gameStatus", this.gameStatus}, new String[]{"gameDetail", this.gameDetail}, new String[]{"spriteStatus", this.spriteStatus}, new String[]{"spriteDetail", this.spriteDetail}, new String[]{"spriteDate", this.spriteDate}};
            for (int i = 0; i < 11; i++) {
                String[] strArr2 = strArr[i];
                jSONObject.put(strArr2[0], strArr2[1]);
            }
            jSONObject.put("gameKnown", this.gameKnown);
            jSONObject.put("spritesKnown", this.spritesKnown);
            return jSONObject.toString();
        }

        static Report parse(String str) throws JSONException {
            JSONObject jSONObject = new JSONObject(str);
            Report report = new Report(jSONObject.getLong("checked"));
            report.edition = jSONObject.getString("edition");
            report.root = jSONObject.getString("root");
            report.installedVersion = jSONObject.getString("installedVersion");
            report.installedRevision = jSONObject.getString("installedRevision");
            report.latestVersion = jSONObject.getString("latestVersion");
            report.latestRevision = jSONObject.getString("latestRevision");
            report.gameStatus = jSONObject.getString("gameStatus");
            report.gameDetail = jSONObject.getString("gameDetail");
            report.spriteStatus = jSONObject.getString("spriteStatus");
            report.spriteDetail = jSONObject.getString("spriteDetail");
            report.spriteDate = jSONObject.getString("spriteDate");
            report.gameKnown = jSONObject.getBoolean("gameKnown");
            report.spritesKnown = jSONObject.getBoolean("spritesKnown");
            return report;
        }
    }

    public static Report check(Context c,GameLibrary.Game game,GameLibrary.Progress progress) throws IOException {
        return check(game,GameLibrary.gameFolder(c,game).getCanonicalFile(),GameLibrary.revision(c,game),GameLibrary.installed(c,game),GameUpdates::get,System.currentTimeMillis(),progress);
    }
    static Report check(GameLibrary.Game game,File folder,String revision,boolean installed,Fetcher fetch,long now,GameLibrary.Progress progress) throws IOException {
        Report r=new Report(now);r.edition=game.id;r.root=folder.getCanonicalPath();r.installedRevision=sha(revision)?revision:"";
        try{r.installedVersion=version(readLocal(new File(folder,"Data/Scripts/001_Settings.rb"),TEXT_LIMIT),game);}catch(IOException ignored){}
        if(!installed)r.installedVersion="Not installed";
        emit(progress,"Checking official "+(game==GameLibrary.Game.HOENN?"Hoenn":"Kanto")+" release…");
        try {
            String revisionValue=new JSONObject(fetch.get(API+"infinitefusion/"+game.repo+"/branches/releases",TEXT_LIMIT)).getJSONObject("commit").getString("sha");
            if(!sha(revisionValue))throw new IOException("Official release response has no valid revision");
            r.latestRevision=revisionValue;
            r.latestVersion=version(content(fetch.get(API+"infinitefusion/"+game.repo+"/contents/Data/Scripts/001_Settings.rb?ref="+r.latestRevision,TEXT_LIMIT)),game);
            if(r.latestVersion.isEmpty())throw new IOException("Official game version could not be read");
            if(!installed){r.gameStatus="Official release available";r.gameDetail="This edition is not installed in this slot.";}
            else if(r.installedRevision.equals(r.latestRevision)&&(r.installedVersion.isEmpty()||compareVersions(r.latestVersion,r.installedVersion)==0)){
                r.gameStatus="Game is up to date";r.gameDetail="Installed release revision matches the official release branch.";
            }else if(!r.installedVersion.isEmpty()){
                int newer=compareVersions(r.latestVersion,r.installedVersion);
                if(newer>0){r.gameStatus="Game update available";r.gameDetail="A newer official game version is available.";}
                else if(newer<0){r.gameStatus="Installed version is newer";r.gameDetail="Your installed version is ahead of the official release checked.";}
                else if(r.installedRevision.isEmpty()){r.gameStatus="Game version matches";r.gameDetail="This imported folder has no release revision marker, so matching patch revisions cannot be verified.";}
                else {r.gameStatus="Different release build available";r.gameDetail="Version numbers match, but installed and official release revisions differ. Review before replacing a customized installation.";}
            }else {r.gameStatus="Installed version could not be verified";r.gameDetail="The latest official release was found; this folder has no readable version information.";}
            r.gameKnown=true;
        }catch(IOException|JSONException error){if(Thread.currentThread().isInterrupted())throw new IOException("Update check cancelled",error);r.gameStatus="Game update check unavailable";r.gameDetail=message(error);}
        emit(progress,"Checking official sprite-pack announcement and catalogs…");
        try {
            JSONObject tree=new JSONObject(fetch.get(API+SPRITE_REPO+"/git/trees/master",TEXT_LIMIT));
            if(tree.optBoolean("truncated",false))throw new IOException("Official sprite catalog listing is incomplete");
            JSONArray rows=tree.getJSONArray("tree");Map<String,String> remote=new HashMap<>();String settingsBlob="";
            for(int i=0;i<rows.length();i++){
                JSONObject entry=rows.getJSONObject(i);String path=entry.optString("path");
                if((path.equals("CUSTOM_SPRITES")||path.equals("BASE_SPRITES")||path.equals("Settings.rb"))&&entry.optString("type").equals("blob")){
                    String hash=entry.getString("sha");long length=entry.optLong("size",-1);
                    if(!sha(hash)||length<0||length>CATALOG_LIMIT)throw new IOException("Invalid official sprite catalog metadata");
                    if(path.equals("Settings.rb"))settingsBlob=hash;else remote.put(path,hash);
                }
            }
            if(remote.size()!=2||settingsBlob.isEmpty())throw new IOException("Official sprite catalogs or announcement are missing");
            String config=content(fetch.get(API+SPRITE_REPO+"/git/blobs/"+settingsBlob,TEXT_LIMIT));
            int month=integer(config,"NEWEST_SPRITEPACK_MONTH"),year=integer(config,"NEWEST_SPRITEPACK_YEAR");
            if(month<1||month>12||year<2000||year>2200)throw new IOException("Sprite-pack announcement has no valid date");
            r.spriteDate=new java.text.DateFormatSymbols(Locale.getDefault()).getMonths()[month-1]+" "+year;
            int same=0,missing=0,different=0;StringBuilder detail=new StringBuilder();
            for(String name:new String[]{"CUSTOM_SPRITES","BASE_SPRITES"}){
                interrupted();File local=new File(folder,"Data/sprites/"+name);String label=name.equals("CUSTOM_SPRITES")?"Fusion catalog":"Base Pokémon catalog";
                if(!local.isFile()){detail.append(label).append(": not installed / unavailable\n");missing++;}
                else if(blobHash(local).equals(remote.get(name))){detail.append(label).append(": matches official catalog\n");same++;}
                else{detail.append(label).append(": differs from official catalog\n");different++;}
            }
            r.spriteStatus=same==2?"Sprite catalogs are up to date":missing==2?"Sprite catalog data is not installed":different>0?"New or different sprite catalog available":"Sprite catalog data is incomplete";
            r.spriteDetail=detail.toString().trim()+"\nCatalog matching checks the sprite lists, not every cached image or custom sprite. The announced pack date is not treated as proof of an installed pack.";
            if(same!=2)r.spriteDetail+="\nThe game's Sprite Options → manual sprite update refreshes its data and cached sheets.";
            r.spritesKnown=true;
        }catch(IOException|JSONException error){if(Thread.currentThread().isInterrupted())throw new IOException("Update check cancelled",error);r.spriteStatus="Sprite update check unavailable";r.spriteDetail=message(error);}
        interrupted();return r;
    }

    public static void remember(Context context, GameLibrary.Game game, Report report) {
        if (report.gameKnown && report.spritesKnown) {
            try {
                context.getSharedPreferences("pfd-update-checks", 0).edit().putString(game.id, report.json()).apply();
            } catch (JSONException unused) {
            }
        }
    }

    public static Report previous(Context context, GameLibrary.Game game) {
        String string = context.getSharedPreferences("pfd-update-checks", 0).getString(game.id, null);
        if (string == null) {
            return null;
        }
        try {
            Report report = Report.parse(string);
            if (report.edition.equals(game.id) && report.root.equals(GameLibrary.gameFolder(context, game).getCanonicalPath())) {
                return report;
            }
            return null;
        } catch (IOException | JSONException unused) {
            return null;
        }
    }

    static String version(String str, GameLibrary.Game game) {
        Matcher matcher = Pattern.compile("(?m)^\\s*" + (game == GameLibrary.Game.HOENN ? "HOENN_VERSION_NUMBER" : "GAME_VERSION_NUMBER") + "\\s*=\\s*[\"']([0-9]+(?:\\.[0-9]+){1,3})[\"']").matcher(str);
        return (!matcher.find() || matcher.group(1).length() > 24) ? "" : matcher.group(1);
    }

    static int compareVersions(String str, String str2) throws IOException {
        if (!str.matches("[0-9]+(?:\\.[0-9]+){1,3}") || !str2.matches("[0-9]+(?:\\.[0-9]+){1,3}")) {
            throw new IOException("Unrecognized game version");
        }
        String[] strArrSplit = str.split("\\.");
        String[] strArrSplit2 = str2.split("\\.");
        int i = 0;
        while (i < Math.max(strArrSplit.length, strArrSplit2.length)) {
            try {
                int i2 = i < strArrSplit.length ? Integer.parseInt(strArrSplit[i]) : 0;
                int i3 = i < strArrSplit2.length ? Integer.parseInt(strArrSplit2[i]) : 0;
                if (i2 != i3) {
                    return Integer.compare(i2, i3);
                }
                i++;
            } catch (NumberFormatException e) {
                throw new IOException("Unrecognized game version", e);
            }
        }
        return 0;
    }

    private static int integer(String str, String str2) throws IOException {
        Matcher matcher = Pattern.compile("(?m)^\\s*" + str2 + "\\s*=\\s*([0-9]{1,4})(?:\\s|#|$)").matcher(str);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        throw new IOException("Missing sprite-pack date");
    }

    private static String content(String str) throws JSONException, IOException {
        JSONObject jSONObject = new JSONObject(str);
        if (!jSONObject.optString("encoding").equals("base64")) {
            throw new IOException("Unsupported official source response");
        }
        try {
            return new String(Base64.decode(jSONObject.getString("content"), 0), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid official source encoding", e);
        }
    }

    static String blobHash(File file) throws IOException {
        long size=file.length(),stamp=file.lastModified();if(size>CATALOG_LIMIT)throw new IOException("Installed sprite catalog exceeds the check limit");
        try {
            MessageDigest digest=MessageDigest.getInstance("SHA-1");digest.update(("blob "+size+"\0").getBytes(StandardCharsets.US_ASCII));long total=0;
            try(InputStream in=new BufferedInputStream(new FileInputStream(file))){byte[] bytes=new byte[65536];int count;
                while((count=in.read(bytes))!=-1){interrupted();total+=count;if(total>CATALOG_LIMIT)throw new IOException("Sprite catalog changed during checking");digest.update(bytes,0,count);}}
            if(total!=size||file.length()!=size||file.lastModified()!=stamp)throw new IOException("Sprite catalog changed during checking");
            StringBuilder hex=new StringBuilder();for(byte value:digest.digest())hex.append(String.format(Locale.ROOT,"%02x",value&255));return hex.toString();
        }catch(NoSuchAlgorithmException error){throw new IOException(error);}
    }

    private static String readLocal(File file, int i) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            String str = read(fileInputStream, i);
            fileInputStream.close();
            return str;
        } catch (Throwable th) {
            try {
                fileInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static String get(String str, int i) throws IOException {
        interrupted();
        URL url = new URL(str);
        int i2 = 0;
        while (i2 < 4) {
            if (!url.getProtocol().equals("https") || !url.getHost().equals("api.github.com") || url.getUserInfo() != null) {
                throw new IOException("Unexpected update host");
            }
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setInstanceFollowRedirects(false);
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setRequestProperty("Accept", "application/vnd.github+json");
            httpURLConnection.setRequestProperty("User-Agent", "PokeFusionDS/0.3.9");
            try {
                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode < 300 || responseCode >= 400) {
                    if (responseCode != 200) {
                        throw new IOException((responseCode == 403 || responseCode == 429) ? "Official update service is rate limited. Try again later." : "Official update service returned HTTP " + responseCode);
                    }
                    InputStream inputStream = httpURLConnection.getInputStream();
                    try {
                        String str2 = read(inputStream, i);
                        if (inputStream != null) {
                            inputStream.close();
                        }
                        httpURLConnection.disconnect();
                        return str2;
                    } catch (Throwable th) {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                    }
                }
                String headerField = httpURLConnection.getHeaderField("Location");
                if (headerField == null) {
                    throw new IOException("Missing update redirect");
                }
                URL url2 = new URL(url, headerField);
                httpURLConnection.disconnect();
                i2++;
                url = url2;
            } catch (Throwable th3) {
                httpURLConnection.disconnect();
                throw th3;
            }
        }
        throw new IOException("Too many update redirects");
    }

    private static String read(InputStream inputStream, int i) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        while (true) {
            int i2 = inputStream.read(bArr);
            if (i2 == -1) {
                return new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
            }
            interrupted();
            if (byteArrayOutputStream.size() + i2 > i) {
                throw new IOException("Update response is too large");
            }
            byteArrayOutputStream.write(bArr, 0, i2);
        }
    }

    private static boolean sha(String str) {
        return str != null && str.matches("[a-f0-9]{40}");
    }

    private static void interrupted() throws IOException {
        if (Thread.currentThread().isInterrupted()) {
            throw new IOException("Update check cancelled");
        }
    }

    private static void emit(GameLibrary.Progress progress, String str) throws IOException {
        interrupted();
        if (progress != null) {
            progress.report(str);
        }
    }

    private static String message(Exception exc) {
        String message = exc.getMessage();
        return message == null ? "Could not read official update information" : message;
    }
}
