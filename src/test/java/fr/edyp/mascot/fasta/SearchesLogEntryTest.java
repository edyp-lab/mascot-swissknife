package fr.edyp.mascot.fasta;

import java.io.*;
import java.nio.file.Files;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SearchesLogEntryTest {


  @Test
  public void testCreateSearchesLogEntry() throws IOException {
    File datFile = new File(SearchesLogEntryTest.class.getResource("/F071232.dat").getFile());
    if (!datFile.exists()) {
      throw new AssertionError("F071232.dat does not exist");
    }

    String entry = DBUsageLog.createSearchesLogEntry(datFile);
    System.out.println("testCreateSearchesLogEntry:\n" + entry);

    String[] parts = entry.split("\t", -1);
    if (parts.length != 16) {
      throw new AssertionError("Expected 16 columns, got " + parts.length);
    }
    assertEquals("Wrong job id", "71232", parts[0]);
    assertEquals("Wrong dbs", "UPS1_2,Contaminants_D", parts[2]);
    assertEquals("Wrong user", "AB", parts[3]);
    assertEquals("Wrong email", "ab@cnrs.fr", parts[4]);
    assertEquals("Wrong title", "MyTitle (Crisss-1)", parts[5]);
    assertEquals("Wrong dat path", "../data/20150206/F071232.dat", parts[6]);
    assertTrue("Wrong start time: " + parts[7], parts[7].contains("Feb  6") && parts[7].contains("2015"));
    assertEquals("Wrong duration", " 26", parts[8]);
    assertEquals("Wrong status", "User read res ", parts[9]);
    assertEquals("Wrong pr", "  0", parts[10]);
    assertEquals("Wrong type", "MIS", parts[11]);
    assertEquals("Wrong enzyme", "Yes", parts[12]);
    assertEquals("Wrong userid", "0", parts[14]);
    assertEquals("Wrong raw file", "E:\\MGF_MZDB\\Standards\\OVEMB150205_27.raw.mgf", parts[15]);
  }

  @Test
  public void testCreateSearchesLogEntryWithOverrides() throws IOException {
    File datFile = new File(SearchesLogEntryTest.class.getResource("/F071232.dat").getFile());
    String entry = DBUsageLog.createSearchesLogEntry(datFile, "106434", "132.123.12.123", "User read res ");
    System.out.println("testCreateSearchesLogEntryWithOverrides:\n" + entry);

    String[] parts = entry.split("\t", -1);
    if (!"106434".equals(parts[1])) throw new AssertionError("Wrong pid: " + parts[1]);
    if (!"132.123.12.123".equals(parts[13])) throw new AssertionError("Wrong ip: " + parts[13]);
  }

  @Test
  public void testAppendSearchesLogEntry() throws IOException {
    File datFile = new File(SearchesLogEntryTest.class.getResource("/F071232.dat").getFile());
    File tempLog = File.createTempFile("test_append_searches", ".log");
    tempLog.deleteOnExit();

    DBUsageLog.appendSearchesLogEntry(datFile, tempLog, "106434", "132.123.12.123", "User read res ");

    List<String> lines = Files.readAllLines(tempLog.toPath());
    if (lines.size() != 1) {
      throw new AssertionError("Expected 1 line, got " + lines.size());
    }

    DBUsageLog dbUsageLog = new DBUsageLog(tempLog.getAbsolutePath(), null);
    dbUsageLog.printFastaDBInfo("Contaminants_D", null, true);
    dbUsageLog.printFastaDBInfo("UPS1_2", null, true);
  }

  @Test
  public void testCliCommand() throws Exception {
    File tempOut = File.createTempFile("test_cli_searches", ".log");
    tempOut.deleteOnExit();
    File datFile = new File(SearchesLogEntryTest.class.getResource("/F071232.dat").getFile());
    String[] args = new String[] {
        "create_log_entry",
        "-i", datFile.getAbsolutePath(),
        "-s", tempOut.getAbsolutePath()
    };
    FastaUtil.main(args);

    List<String> lines = Files.readAllLines(tempOut.toPath());
    if (lines.size() != 1) {
      throw new AssertionError("CLI execution did not write expected line to -s file");
    }
    if (!lines.get(0).startsWith("71232\t")) {
      throw new AssertionError("Line does not start with 71232: " + lines.get(0));
    }
  }
}
