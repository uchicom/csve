// (C) 2026 uchicom
package com.uchicom.csve.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CSVWriterTest {

  @Test
  void writeEscapedCells(@TempDir File directory) throws Exception {
    File file = new File(directory, "cells.csv");
    try (CSVWriter<?> writer = new CSVWriter<>(file, "UTF-8")) {
      writer.write(
          Collections.singletonList(
              new CellInfo[] {
                new StringCellInfo("東京,大阪"), new StringCellInfo("a\"b"), new StringCellInfo(null)
              }));
    }
    assertThat(Files.readString(file.toPath(), StandardCharsets.UTF_8))
        .isEqualTo("\"東京,大阪\",\"a\"\"b\"," + System.lineSeparator());
  }

  private record Row(String name, String note) {}

  @Test
  void writeMappedRecords() throws Exception {
    StringWriter output = new StringWriter();
    try (CSVWriter<Row> writer = new CSVWriter<>(output, Row::note, Row::name)) {
      writer.write(new Row("東京", "a,\"b\""));
      writer.write(new Row(null, "a\r\nb"));
      writer.write(new Row("x\ry", "x\ny"));
      writer.write(new Row("", "plain"));
    }
    String nl = System.lineSeparator();
    assertThat(output.toString())
        .isEqualTo(
            "\"a,\"\"b\"\"\",東京"
                + nl
                + "\"a\r\nb\","
                + nl
                + "\"x\ny\",\"x\ry\""
                + nl
                + "plain,"
                + nl);
  }

  @Test
  void writeWithCharset() throws Exception {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    try (CSVWriter<Row> writer = new CSVWriter<>(output, StandardCharsets.UTF_16LE, Row::name)) {
      writer.write(new Row("大阪", "unused"));
    }
    assertThat(output.toString(StandardCharsets.UTF_16LE)).isEqualTo("大阪" + System.lineSeparator());
  }
}
