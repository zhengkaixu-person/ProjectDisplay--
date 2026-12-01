package com.zkxproject.project_display.entity;


import java.util.List;

public class Project {

  private long id;
  private String name;
  private String introduce;
  private long type;
  private long displayForm;
  private String projectYear;
  private String projectDate;
  private String myRole;
  private List<String> tech;
  private String projectBackground;
  private String myJobPart;
  private List<String> projectStar;
  private String urlPc;
  private String urlMobile;
  private String showColor;
  private String headerPageImages;


  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }


  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }


  public String getIntroduce() {
    return introduce;
  }

  public void setIntroduce(String introduce) {
    this.introduce = introduce;
  }


  public long getType() {
    return type;
  }

  public void setType(long type) {
    this.type = type;
  }


  public long getDisplayForm() {
    return displayForm;
  }

  public void setDisplayForm(long displayForm) {
    this.displayForm = displayForm;
  }


  public String getProjectYear() {
    return projectYear;
  }

  public void setProjectYear(String projectYear) {
    this.projectYear = projectYear;
  }


  public String getProjectDate() {
    return projectDate;
  }

  public void setProjectDate(String projectDate) {
    this.projectDate = projectDate;
  }


  public String getMyRole() {
    return myRole;
  }

  public void setMyRole(String myRole) {
    this.myRole = myRole;
  }


  public List<String> getTech() {
    return tech;
  }

  public void setTech(List<String> tech) {
    this.tech = tech;
  }


  public String getProjectBackground() {
    return projectBackground;
  }

  public void setProjectBackground(String projectBackground) {
    this.projectBackground = projectBackground;
  }


  public String getMyJobPart() {
    return myJobPart;
  }

  public void setMyJobPart(String myJobPart) {
    this.myJobPart = myJobPart;
  }


  public List<String> getProjectStar() {
    return projectStar;
  }

  public void setProjectStar(List<String> projectStar) {
    this.projectStar = projectStar;
  }


  public String getUrlPc() {
    return urlPc;
  }

  public void setUrlPc(String urlPc) {
    this.urlPc = urlPc;
  }


  public String getUrlMobile() {
    return urlMobile;
  }

  public void setUrlMobile(String urlMobile) {
    this.urlMobile = urlMobile;
  }


  public String getShowColor() {
    return showColor;
  }

  public void setShowColor(String showColor) {
    this.showColor = showColor;
  }


  public String getHeaderPageImages() {
    return headerPageImages;
  }

  public void setHeaderPageImages(String headerPageImages) {
    this.headerPageImages = headerPageImages;
  }

}
