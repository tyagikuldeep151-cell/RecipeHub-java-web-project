package com.recipehub.model;
import java.time.Instant;
public record Review(long id, long recipeId, long userId, String userName, int rating, String comment, Instant createdAt) {}
