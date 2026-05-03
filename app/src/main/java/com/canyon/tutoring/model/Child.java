/*
 * Child.java
 *
 * Purpose: Represents a child linked to a parent account
 * Layer:   Model
 * Pattern: POJO for Firestore
 *
 * User Stories: US-11
 *
 * Outstanding issues:
 *   - none
 */
package com.canyon.tutoring.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Child model representing a child document in the users subcollection.
 */
public class Child {
    /**
     * Holds the childId value.
     */
    private String childId;
    /**
     * Holds the firstName value.
     */
    private String firstName;
    /**
     * Holds the lastName value.
     */
    private String lastName;
    /**
     * Holds the grade value.
     */
    private String grade;
    /**
     * Holds the email value.
     */
    private String email;
    /**
     * Holds the age value.
     */
    private int age;
    /**
     * Holds the subjects value.
     */
    private List<String> subjects;
    /**
     * Holds the createdAt value.
     */
    private Timestamp createdAt;

    /** No-arg constructor required for Firestore deserialization. */
    /**
     * Creates a new Child instance.
     */
    public Child() {
        subjects = new ArrayList<>();
    }

    /**
     * Returns the child's full name.
     * @return full name string
     */
    @Exclude
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        }
        return firstName != null ? firstName : "";
    }

    /**
     * Returns initials for avatar.
     * @return uppercase initials
     */
    @Exclude
    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        if (firstName != null && !firstName.isEmpty()) {
            sb.append(firstName.charAt(0));
        }
        if (lastName != null && !lastName.isEmpty()) {
            sb.append(lastName.charAt(0));
        }
        return sb.toString().toUpperCase();
    }

    @Override
    /**
     * Equals and returns the result.
     *
     * @param o the o value
     * @return the boolean value
     */
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Child child = (Child) o;
        return Objects.equals(childId, child.childId);
    }

    @Override
    /**
     * Hash code and returns the result.
     *
     * @return the int value
     */
    public int hashCode() {
        return Objects.hash(childId);
    }

    /** Returns the child's unique ID. */
    public String getChildId() { return childId; }

    /** Sets the child's unique ID. */
    public void setChildId(String childId) { this.childId = childId; }

    /** Returns the child's first name. */
    public String getFirstName() { return firstName; }

    /** Sets the child's first name. */
    public void setFirstName(String firstName) { this.firstName = firstName; }

    /** Returns the child's last name. */
    public String getLastName() { return lastName; }

    /** Sets the child's last name. */
    public void setLastName(String lastName) { this.lastName = lastName; }

    /** Returns the child's grade level. */
    public String getGrade() { return grade; }

    /** Sets the child's grade level. */
    public void setGrade(String grade) { this.grade = grade; }

    /** Returns the child's email. */
    public String getEmail() { return email; }

    /** Sets the child's email. */
    public void setEmail(String email) { this.email = email; }

    /** Returns the child's age. */
    public int getAge() { return age; }

    /** Sets the child's age. */
    public void setAge(int age) { this.age = age; }

    /** Returns the list of subjects the child needs help with. */
    public List<String> getSubjects() { return subjects; }

    /** Sets the list of subjects the child needs help with. */
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }

    /** Returns the record creation timestamp. */
    public Timestamp getCreatedAt() { return createdAt; }

    /** Sets the record creation timestamp. */
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
