private static final List<String> SECTIONS = Arrays.asList("What's New", "Improvements", "Bug Fixes");
private static final String REPO_URL = "https://github.com/ChindeaOne/SkyblockCollectionTracker-fabric";
private static final String SEMVER_REGEX = "^\\d+\\.\\d+\\.\\d+$";

void main(String[] args) {
    Map<String, Map<String, List<String>>> entries = parseChangelog();
    String tag = args[0];

    if (!tag.matches(SEMVER_REGEX)) {
        System.err.println("Error: Not a semver tag: " + tag);
        System.exit(1);
    }
    if (!entries.containsKey(tag)) {
        System.err.println("Error: CHANGELOG.md has no entry for " + tag);
        System.exit(1);
    }

    int patch = Integer.parseInt(tag.split("\\.")[2]);
    boolean prerelease = patch != 0;

    List<String> versions = new ArrayList<>();
    versions.add(tag);
    List<String> tags = allTags();
    int idx = tags.contains(tag) ? tags.indexOf(tag) : tags.size();

    String prevFull = null;
    for (int i = idx - 1; i >= 0; i--) {
        int prevPatch = Integer.parseInt(tags.get(i).split("\\.")[2]);
        if (prevPatch == 0) {
            prevFull = tags.get(i);
            break;
        }
    }

    String prev;
    if (prerelease) {
        prev = idx > 0 ? tags.get(idx - 1) : null;
    } else {
        prev = prevFull;

        if (prevFull != null) {
            List<String> betas = new ArrayList<>();
            for (String t : tags) {
                int patchNum = Integer.parseInt(t.split("\\.")[2]);
                if (versionCompare(prevFull, t) < 0 && versionCompare(t, tag) < 0 && patchNum != 0) {
                    betas.add(t);
                }
            }
            betas.sort((a, b) -> versionCompare(b, a));
            versions.addAll(betas);
        }
    }

    List<String> missing = new ArrayList<>();
    for (String v : versions) {
        if (!entries.containsKey(v)) {
            missing.add(v);
        }
    }

    if (!missing.isEmpty()) {
        System.err.println("Warning: No changelog entries for " + String.join(", ", missing) + ". Skipping...");
        versions.removeAll(missing);
    }

    List<String> blocks = new ArrayList<>();
    for (String section : SECTIONS) {
        List<String> lines = new ArrayList<>();

        for (String v : versions) {
            List<String> secLines = entries.get(v).get(section);
            if (secLines != null) lines.addAll(secLines);

        }

        if (!lines.isEmpty()) {
            blocks.add("## " + section + "\n" + String.join("\n", lines));
        }
    }

    if (blocks.isEmpty()) {
        System.err.println("Error: No notes found for " + tag);
        System.exit(1);
    }

    StringBuilder sb = new StringBuilder(String.join("\n---\n", blocks)).append("\n---\n");
    if (prev != null) {
        sb.append("**Full Changelog**: [").append(prev).append("...").append(tag).append("](")
                .append(REPO_URL).append("/compare/").append(prev).append("...").append(tag).append(")\n\n");
    }

    sb.append("Please report any issues with the mod [here](").append(REPO_URL).append("/issues)\n");
    System.out.print(sb);
}

private static List<String> allTags() {
    List<String> tags = new ArrayList<>();
    try {
        Process process = new ProcessBuilder("git", "tag", "--list").start();
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.matches(SEMVER_REGEX)) {
                tags.add(line);
            }
        }
        process.waitFor();
    } catch (IOException | InterruptedException e) {
        e.printStackTrace();
    }

    tags.sort((a, b) -> versionCompare(a, b));
    return tags;
}

private static int versionCompare(String a, String b) {
    String[] pa = a.split("\\.");
    String[] pb = b.split("\\.");

    for (int i = 0; i < 3; i++) {
        int c = Integer.compare(Integer.parseInt(pa[i]), Integer.parseInt(pb[i]));
        if (c != 0) return c;
    }

    return 0;
}

private static Map<String, Map<String, List<String>>> parseChangelog() {
    Map<String, Map<String, List<String>>> entries = new HashMap<>();
    String version = null;
    String section = null;

    try (BufferedReader br = new BufferedReader(new FileReader("CHANGELOG.md"))) {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isBlank() || line.strip().equals("---")) continue;

            if (line.startsWith("## ")) {
                String text = line.substring(3).trim();
                if (text.matches(SEMVER_REGEX)) {
                    version = text;
                    entries.putIfAbsent(version, new HashMap<>());
                    section = null;
                } else if (SECTIONS.contains(text)) {
                    if (version == null) {
                        System.err.println("Error: Section found before version in CHANGELOG.md: " + text);
                        System.exit(1);
                    }

                    section = text;
                    entries.get(version).putIfAbsent(section, new ArrayList<>());
                } else {
                    System.err.println("Error: Unknown section in CHANGELOG.md: " + text);
                    System.exit(1);
                }
            } else if (version != null && section != null) {
                entries.get(version).get(section).add(line);
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }

    return entries;
}
