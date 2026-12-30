// (C) 2006 uchicom
package com.uchicom.csve.util;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Function;

/**
 * @author uchiyama
 */
public class CSVWriter<T> implements Closeable {

  public BufferedWriter writer;
  private final List<Function<? super T, String>> columns;

  public CSVWriter(String fileName, String enc) throws IOException {
    this(new File(fileName), enc);
  }

  public CSVWriter(File file, String enc) throws IOException {
    this(Files.newBufferedWriter(file.toPath(), Charset.forName(enc)));
  }

  @SafeVarargs
  public CSVWriter(OutputStream output, Charset charset, Function<? super T, String>... columns) {
    this(new OutputStreamWriter(output, charset), columns);
  }

  /** 指定された関数の順にレコードから各列の値を取得する. */
  @SafeVarargs
  public CSVWriter(Writer output, Function<? super T, String>... columns) {
    writer = output instanceof BufferedWriter buffered ? buffered : new BufferedWriter(output);
    this.columns = List.of(columns);
  }

  /** レコードを1行書き込む. nullの値は空欄とする. */
  public void write(T record) throws IOException {
    if (columns.isEmpty()) {
      throw new IllegalStateException("No columns configured");
    }
    for (int i = 0; i < columns.size(); i++) {
      if (i > 0) {
        writer.write(',');
      }
      writeField(columns.get(i).apply(record));
    }
    writer.newLine();
  }

  public void write(List<CellInfo[]> csvList) throws IOException {
    for (CellInfo[] row : csvList) {
      for (int i = 0; i < row.length; i++) {
        if (i > 0) {
          writer.write(',');
        }
        writeField(row[i].toString());
      }
      writer.newLine();
    }
    writer.flush();
  }

  private void writeField(String value) throws IOException {
    if (value == null) {
      return;
    }
    if (value.indexOf(',') >= 0
        || value.indexOf('"') >= 0
        || value.indexOf('\r') >= 0
        || value.indexOf('\n') >= 0) {
      writer.write('"');
      writer.write(value.replace("\"", "\"\""));
      writer.write('"');
    } else {
      writer.write(value);
    }
  }

  @Override
  public void close() throws IOException {
    writer.close();
  }
}
