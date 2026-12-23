package edu.sst.campusequipmentlending.dto;

import java.util.List;

public final class RequestValues {
  private RequestValues() {}

  public static String trim(String value) {
    return value == null ? null : value.trim();
  }

  public static List<String> trimAll(List<String> values) {
    return values == null ? null : values.stream().map(RequestValues::trim).toList();
  }
}
