import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

public class Populate {

    private static final String DATA_FOLDER = "database_population/cleaned_data";
    private static final String DDL_FILE = "sql/create-tables.sql";
    private static final int BATCH_SIZE = 5000;

    public static Connection connectDb() throws SQLException {
        // Read username and password from auth.cfg
        Properties prop = new Properties();
        try (FileInputStream configFile = new FileInputStream("auth.cfg")) {
            prop.load(configFile);
        } catch (FileNotFoundException ex) {
            System.out.println("Could not find auth.cfg");
            System.exit(1);
        } catch (IOException ex) {
            System.out.println("Error reading auth.cfg");
            System.exit(1);
        }

        String username = prop.getProperty("username");
        String password = prop.getProperty("password");

        if (username == null || password == null) {
            System.out.println("Username or password not provided.");
            System.exit(1);
        }

        String connectionUrl = "jdbc:sqlserver://uranium.cs.umanitoba.ca:1433;"
                + "database=cs3380;"
                + "user=" + username.trim() + ";"
                + "password=" + password.trim() + ";"
                + "encrypt=false;"
                + "trustServerCertificate=false;"
                + "loginTimeout=30;";

        Connection conn = DriverManager.getConnection(connectionUrl);
        conn.setAutoCommit(false);
        return conn;
    }

    public static void insertRows(Connection conn, String tableName, String sql, List<Object[]> rows)
            throws SQLException {
        // Insert data in batches so it runs faster on Uranium
        if (rows.isEmpty()) {
            System.out.println(tableName + ": 0 rows");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int count = 0;
            for (Object[] row : rows) {
                for (int i = 0; i < row.length; i++) {
                    Object val = row[i];
                    int idx = i + 1;
                    if (val == null) {
                        ps.setNull(idx, Types.VARCHAR);
                    } else if (val instanceof String) {
                        ps.setString(idx, (String) val);
                    } else if (val instanceof Integer) {
                        ps.setInt(idx, (Integer) val);
                    } else if (val instanceof Float) {
                        ps.setFloat(idx, (Float) val);
                    } else if (val instanceof Double) {
                        ps.setDouble(idx, (Double) val);
                    } else if (val instanceof BigDecimal) {
                        ps.setBigDecimal(idx, (BigDecimal) val);
                    } else {
                        ps.setObject(idx, val);
                    }
                }
                ps.addBatch();
                count++;

                if (count % BATCH_SIZE == 0) {
                    ps.executeBatch();
                    conn.commit();
                }
            }
            if (count % BATCH_SIZE != 0) {
                ps.executeBatch();
                conn.commit();
            }
        }
        System.out.println(tableName + ": inserted " + rows.size() + " rows");
    }

    public static void createTables(Connection conn) throws IOException, SQLException {
        // Run the SQL file to reset and create all tables
        String sqlScript = Files.readString(Paths.get(DDL_FILE), StandardCharsets.UTF_8);

        try (Statement stmt = conn.createStatement()) {
            for (String statement : sqlScript.split(";")) {
                String s = statement.trim();
                if (s.isEmpty() || s.toUpperCase().startsWith("USE ")) {
                    continue;
                }
                stmt.execute(s);
            }
        }
        conn.commit();
        System.out.println("Tables created.");
    }

    public static void main(String[] args) {
        try (Connection conn = connectDb()) {
            createTables(conn);

            // Road
            List<Map<String, String>> df = readCsv(DATA_FOLDER + "/road_segment.csv");

            // Group by street name and qualifier to get total road range
            Map<String, double[]> roadRanges = new LinkedHashMap<>();
            Map<String, String[]> roadNames = new HashMap<>();

            for (Map<String, String> row : df) {
                String name = getStr(row, "street_name");
                String qual = getStr(row, "street_qualifier");
                Double begin = getDouble(row, "begin_measure");
                Double end = getDouble(row, "end_measure");

                if (name == null || qual == null || begin == null || end == null)
                    continue;
                if (begin < 0 || end < begin)
                    continue;

                String key = name + "\0" + qual;
                double[] range = roadRanges.get(key);
                if (range == null) {
                    roadRanges.put(key, new double[] { begin, end });
                    roadNames.put(key, new String[] { name, qual });
                } else {
                    if (begin < range[0])
                        range[0] = begin;
                    if (end > range[1])
                        range[1] = end;
                }
            }

            List<Object[]> roadRows = new ArrayList<>();
            Set<String> validRoads = new HashSet<>();
            Map<String, String[]> roadLookup = new HashMap<>();

            for (Map.Entry<String, double[]> entry : roadRanges.entrySet()) {
                String key = entry.getKey();
                String[] pair = roadNames.get(key);
                String name = pair[0];
                String qual = pair[1];
                double[] range = entry.getValue();

                roadRows.add(new Object[] { name, qual, round6(range[0]), round6(range[1]) });
                validRoads.add(key);

                // Save uppercase name -> (name, qualifier) to match with addresses later
                String upperKey = name.toUpperCase();
                if (!roadLookup.containsKey(upperKey) || qual.equals("A")) {
                    roadLookup.put(upperKey, new String[] { name, qual });
                }
            }

            insertRows(
                    conn, "road",
                    "INSERT INTO road (name, qualifier, startMeasure, endMeasure) VALUES (?, ?, ?, ?)",
                    roadRows);

            // Segment
            df = readCsv(DATA_FOLDER + "/road_block.csv");
            Set<String> seenSeg = new HashSet<>();
            List<Object[]> segRows = new ArrayList<>();

            for (Map<String, String> row : df) {
                String name = getStr(row, "street_name");
                String qual = getStr(row, "street_qualifier");
                Double beginRaw = getDouble(row, "begin_measure");
                Double endRaw = getDouble(row, "end_measure");
                String streetClass = getStr(row, "street_class");
                Double lanesRaw = getDouble(row, "number_of_lanes");
                Double onewayRaw = getDouble(row, "oneway");

                if (name == null || qual == null || beginRaw == null || endRaw == null
                        || streetClass == null || lanesRaw == null || onewayRaw == null) {
                    continue;
                }

                BigDecimal begin = round6(beginRaw);
                BigDecimal end = round6(endRaw);
                int lanes = lanesRaw.intValue();
                if (begin.compareTo(BigDecimal.ZERO) < 0 || end.compareTo(begin) < 0 || lanes < 1) {
                    continue;
                }
                if (!validRoads.contains(name + "\0" + qual))
                    continue;
                if (!seenSeg.add(name + "\0" + qual + "\0" + begin.toPlainString()))
                    continue;

                int oneWay = onewayRaw.intValue() != 0 ? 1 : 0;
                segRows.add(new Object[] { name, qual, begin, end, streetClass, lanes, oneWay });
            }

            insertRows(
                    conn, "segment",
                    "INSERT INTO segment (roadName, roadQualifier, startMeasure, endMeasure, streetClass, numLanes, oneWay) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    segRows);

            // SpeedLimit and SchoolZone
            List<Map<String, String>> dfSl = readCsv(DATA_FOLDER + "/speed_limit.csv");
            Map<String, Object[]> slMap = new LinkedHashMap<>();

            for (Map<String, String> row : dfSl) {
                String name = getStr(row, "street_name");
                String qual = getStr(row, "street_qualifier");
                Double beginRaw = getDouble(row, "begin_measure");
                Double endRaw = getDouble(row, "end_measure");
                Double limitRaw = getDouble(row, "speed_limit");

                if (name == null || qual == null || beginRaw == null || endRaw == null || limitRaw == null) {
                    continue;
                }

                BigDecimal begin = round6(beginRaw);
                BigDecimal end = round6(endRaw);
                int limit = limitRaw.intValue();
                if (begin.compareTo(BigDecimal.ZERO) < 0 || end.compareTo(begin) < 0 || limit < 1) {
                    continue;
                }
                if (!validRoads.contains(name + "\0" + qual))
                    continue;

                String key = name + "\0" + qual + "\0" + begin.toPlainString();
                slMap.putIfAbsent(key, new Object[] { name, qual, begin, end, limit });
            }

            // Add any missing school zones into speedLimit first so FK doesn't fail
            List<Map<String, String>> dfSz = readCsv(DATA_FOLDER + "/school_zone.csv");
            Set<String> seenSz = new HashSet<>();
            List<Object[]> szRows = new ArrayList<>();

            for (Map<String, String> row : dfSz) {
                String name = getStr(row, "street_name");
                String qual = getStr(row, "street_qualifier");
                Double beginRaw = getDouble(row, "begin_measure");
                Double endRaw = getDouble(row, "end_measure");
                String school = getStr(row, "school");
                Double limitRaw = getDouble(row, "speed_limit");

                if (name == null || qual == null || beginRaw == null || endRaw == null
                        || school == null || limitRaw == null) {
                    continue;
                }

                BigDecimal begin = round6(beginRaw);
                BigDecimal end = round6(endRaw);
                int limit = limitRaw.intValue();
                if (begin.compareTo(BigDecimal.ZERO) < 0 || end.compareTo(begin) < 0 || limit < 1) {
                    continue;
                }
                if (!validRoads.contains(name + "\0" + qual))
                    continue;

                String key = name + "\0" + qual + "\0" + begin.toPlainString();
                if (!seenSz.add(key))
                    continue;

                if (!slMap.containsKey(key)) {
                    slMap.put(key, new Object[] { name, qual, begin, end, limit });
                }

                String days = row.getOrDefault("effective_days", "").trim();
                String time = row.getOrDefault("effective_time", "").trim();
                szRows.add(new Object[] { name, qual, begin, school, days, time });
            }

            insertRows(
                    conn, "speedLimit",
                    "INSERT INTO speedLimit (roadName, roadQualifier, startMeasure, endMeasure, maxKmPerHour) VALUES (?, ?, ?, ?, ?)",
                    new ArrayList<>(slMap.values()));
            insertRows(
                    conn, "schoolZone",
                    "INSERT INTO schoolZone (roadName, roadQualifier, startMeasure, schoolName, effectiveDaysDesc, effectiveTimesDesc) VALUES (?, ?, ?, ?, ?, ?)",
                    szRows);

            // PlowZone
            df = readCsv(DATA_FOLDER + "/plow_zone.csv");
            Set<String> validPz = new TreeSet<>();
            for (Map<String, String> row : df) {
                String zone = getStr(row, "plow_zone");
                if (zone != null)
                    validPz.add(zone);
            }
            List<Object[]> pzRows = new ArrayList<>();
            for (String zone : validPz) {
                pzRows.add(new Object[] { zone, "Zone " + zone });
            }
            insertRows(conn, "plowZone", "INSERT INTO plowZone (zoneID, name) VALUES (?, ?)", pzRows);

            // SchoolDivision
            df = readCsv(DATA_FOLDER + "/school_division.csv");
            List<Object[]> sdRows = new ArrayList<>();
            Set<String> validSd = new HashSet<>();
            for (Map<String, String> row : df) {
                String name = getStr(row, "name");
                String website = getStr(row, "website");
                if (name != null && website != null && validSd.add(name)) {
                    sdRows.add(new Object[] { name, website });
                }
            }
            insertRows(conn, "schoolDivision", "INSERT INTO schoolDivision (name, websiteUrl) VALUES (?, ?)", sdRows);

            // Neighbourhood
            df = readCsv(DATA_FOLDER + "/neighborhood.csv");
            List<Object[]> nbRows = new ArrayList<>();
            Set<String> validNb = new HashSet<>();
            for (Map<String, String> row : df) {
                String name = getStr(row, "name");
                if (name != null && validNb.add(name)) {
                    nbRows.add(new Object[] { name });
                }
            }
            insertRows(conn, "neighbourhood", "INSERT INTO neighbourhood (name) VALUES (?)", nbRows);

            // Wards and Address
            df = readCsv(DATA_FOLDER + "/addresses.csv");

            // Convert ward names to integer IDs
            Set<String> wardNames = new TreeSet<>();
            for (Map<String, String> row : df) {
                String w = getStr(row, "ward");
                if (w != null)
                    wardNames.add(w);
            }
            Map<String, Integer> wardToId = new HashMap<>();
            int nextWardId = 1;
            for (String w : wardNames) {
                wardToId.put(w, nextWardId++);
            }

            Set<String> nbWardsSet = new TreeSet<>();
            Set<String> sdWardsSet = new TreeSet<>();
            List<Object[]> addrRows = new ArrayList<>();
            int skipped = 0;

            for (Map<String, String> row : df) {
                Double stNumRaw = getDouble(row, "street_number");
                String stNameRaw = getStr(row, "street_name");
                String nb = getStr(row, "neighbourhood");
                String ward = getStr(row, "ward");
                String sd = getStr(row, "school_division");
                Double sdWardRaw = getDouble(row, "school_division_ward");
                Double lat = getDouble(row, "latitude");
                Double lon = getDouble(row, "longitude");

                if (stNumRaw == null || stNameRaw == null || nb == null || ward == null
                        || sd == null || sdWardRaw == null || lat == null || lon == null) {
                    continue;
                }

                int stNum = stNumRaw.intValue();
                if (stNum < 1 || !validNb.contains(nb) || !validSd.contains(sd)) {
                    skipped++;
                    continue;
                }

                // Match street name + street type against the road table
                String stName = stNameRaw.toUpperCase();
                String stTypeRaw = getStr(row, "street_type");
                String stType = stTypeRaw != null ? stTypeRaw.toUpperCase() : "";
                String fullStreet = (stName + " " + stType).trim();

                String[] roadMatch = roadLookup.get(fullStreet);
                if (roadMatch == null) {
                    roadMatch = roadLookup.get(stName);
                }
                if (roadMatch == null) {
                    skipped++;
                    continue;
                }

                int sdWard = sdWardRaw.intValue();
                int nbWard = wardToId.get(ward);
                String pz = getStr(row, "plow_zone");
                if (pz != null && !validPz.contains(pz)) {
                    pz = null;
                }

                nbWardsSet.add(nb + "\0" + nbWard);
                sdWardsSet.add(sd + "\0" + sdWard);
                addrRows.add(new Object[] {
                        stNum,
                        lat.floatValue(),
                        lon.floatValue(),
                        roadMatch[0],
                        roadMatch[1],
                        nb,
                        nbWard,
                        sd,
                        sdWard,
                        pz
                });
            }

            List<Object[]> nbWardRows = new ArrayList<>();
            for (String key : nbWardsSet) {
                String[] parts = key.split("\0");
                nbWardRows.add(new Object[] { parts[0], Integer.parseInt(parts[1]) });
            }

            List<Object[]> sdWardRows = new ArrayList<>();
            for (String key : sdWardsSet) {
                String[] parts = key.split("\0");
                sdWardRows.add(new Object[] { parts[0], Integer.parseInt(parts[1]) });
            }

            insertRows(
                    conn, "neighbourhoodWard",
                    "INSERT INTO neighbourhoodWard (neighbourhoodName, wardID) VALUES (?, ?)",
                    nbWardRows);
            insertRows(
                    conn, "schoolDivisionWard",
                    "INSERT INTO schoolDivisionWard (schoolDivisionName, wardID) VALUES (?, ?)",
                    sdWardRows);
            insertRows(
                    conn, "address",
                    "INSERT INTO address (streetNumber, latitude, longitude, roadName, roadQualifier, neighbourhood, neighbourhoodWard, schoolDivision, schoolDivisionWard, plowZone) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    addrRows);

            System.out.println("Skipped " + skipped + " address rows.");

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    // --- CSV and parsing helpers ---

    private static List<Map<String, String>> readCsv(String path) throws IOException {
        List<Map<String, String>> rows = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
            String headerLine = br.readLine();
            if (headerLine == null)
                return rows;
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }
            List<String> headers = parseCsvLine(headerLine);

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty())
                    continue;
                List<String> values = parseCsvLine(line);
                Map<String, String> row = new HashMap<>(headers.size() * 2);
                for (int i = 0; i < headers.size() && i < values.size(); i++) {
                    row.put(headers.get(i), values.get(i));
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        fields.add(sb.toString());
        return fields;
    }

    private static String getStr(Map<String, String> row, String col) {
        String val = row.get(col);
        if (val == null)
            return null;
        val = val.trim();
        return val.isEmpty() ? null : val;
    }

    private static Double getDouble(Map<String, String> row, String col) {
        String val = getStr(row, col);
        if (val == null)
            return null;
        try {
            return Double.parseDouble(val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal round6(double val) {
        return BigDecimal.valueOf(val).setScale(6, RoundingMode.HALF_UP);
    }
}