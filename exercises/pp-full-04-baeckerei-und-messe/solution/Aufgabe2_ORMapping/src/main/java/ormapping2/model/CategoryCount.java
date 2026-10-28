package ormapping2.model;

/** Projection: how many exhibitors show products of a category; count(...) is a Long. */
public record CategoryCount(String category, Long exhibitors) {
}
