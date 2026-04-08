package com.lld.design.problems.LinkedIn.entity;

import java.util.ArrayList;
import java.util.List;

public class Profile {

    private String summary;
    private final List<Experience> experiences = new ArrayList<>();
    private final List<Education> educations = new ArrayList<>();


    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void addExperience(Experience experience) {
        experiences.add(experience);
    }

    public void addEducation(Education education) {
        educations.add(education);
    }

    public void display(){
        System.out.println(" Summary: " + (summary != null ? summary: "N/A"));

        System.out.println(" Experience: ");

        if(experiences.isEmpty()){
            System.out.println( "    - None");
        }
        else
            experiences.forEach(experience -> System.out.println(experience));

        System.out.println(" Educations: ");
        if(educations.isEmpty()){
            System.out.println( "    - None");
        }
        else
            educations.forEach(education -> System.out.println(education));



    }

}
