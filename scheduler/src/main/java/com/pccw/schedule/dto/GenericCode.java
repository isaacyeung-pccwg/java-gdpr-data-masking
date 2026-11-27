package com.pccw.schedule.dto;

public class GenericCode {
  private String codeType;
  private String codeCat;
  private String codeValue;
  private String description;

  public String getCodeType() {
    return this.codeType;
  }

  public void setCodeType(String codeType) {
    this.codeType = codeType;
  }

  public String getCodeCat() {
    return this.codeCat;
  }

  public void setCodeCat(String codeCat) {
    this.codeCat = codeCat;
  }

  public String getCodeValue() {
    return this.codeValue;
  }

  public void setCodeValue(String codeValue) {
    this.codeValue = codeValue;
  }

  public String getDescription() {
    return this.description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public GenericCode codeType(String codeType) {
    this.codeType = codeType;
    return this;
  }

  public GenericCode codeCat(String codeCat) {
    this.codeCat = codeCat;
    return this;
  }

  public GenericCode codeValue(String codeValue) {
    this.codeValue = codeValue;
    return this;
  }

  public GenericCode description(String description) {
    this.description = description;
    return this;
  }
}
