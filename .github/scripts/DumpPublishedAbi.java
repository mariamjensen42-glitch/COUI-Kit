import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.ServiceLoader;
import java.util.zip.ZipFile;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPathFactory;
import org.jetbrains.kotlin.abi.tools.AbiFilters;
import org.jetbrains.kotlin.abi.tools.AbiToolsFactory;

class DumpPublishedAbi {
    public static void main(String[] args) throws Exception {
        var output = Path.of(args[0]);
        var abi = ServiceLoader.load(AbiToolsFactory.class).findFirst().orElseThrow().get();
        Files.createDirectories(output);
        var classes = Files.createTempFile("coui-abi-", ".jar");
        try {
            for (int index = 1; index < args.length; index += 2) {
                var module = args[index];
                var archive = publishedAar(module, Path.of(args[index + 1]));
                try (var aar = new ZipFile(archive.toFile())) {
                    var entry = aar.getEntry("classes.jar");
                    if (entry == null) {
                        throw new IllegalStateException(archive + " 缺少 classes.jar");
                    }
                    try (var input = aar.getInputStream(entry)) {
                        Files.copy(input, classes, StandardCopyOption.REPLACE_EXISTING);
                    }
                }

                var dump = new StringBuilder();
                abi.printJvmDump(dump, List.of(classes.toFile()), AbiFilters.Companion.getEMPTY());
                var text = dump.toString().replace("\r\n", "\n").stripTrailing();
                if (text.isEmpty()) {
                    throw new IllegalStateException(archive + " 未生成有效的 JVM ABI");
                }
                Files.writeString(output.resolve(module + ".api"), text + "\n");
            }
        } finally {
            Files.deleteIfExists(classes);
        }
    }

    private static Path publishedAar(String module, Path publication) throws Exception {
        var version = publication.getFileName().toString();
        if (version.endsWith("-SNAPSHOT")) {
            // 发行到文件仓库的 SNAPSHOT 也使用 Maven 时间戳文件名。
            var factory = DocumentBuilderFactory.newDefaultInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var metadata = factory.newDocumentBuilder().parse(publication.resolve("maven-metadata.xml").toFile());
            version = XPathFactory.newDefaultInstance().newXPath().evaluate(
                "/metadata/versioning/snapshotVersions/snapshotVersion[extension='aar' and not(classifier)]/value", metadata
            ).strip();
            if (version.isEmpty()) {
                throw new IllegalStateException(publication + " 缺少 SNAPSHOT AAR 版本记录");
            }
        }
        return publication.resolve(module + "-" + version + ".aar");
    }
}
