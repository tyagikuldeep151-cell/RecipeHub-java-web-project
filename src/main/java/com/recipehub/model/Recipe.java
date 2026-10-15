package com.recipehub.model;

public record Recipe(
  long id,
  long authorId,
  String authorName,
  String title,
  String description,
  String category,
  int prepMinutes,
  int cookMinutes,
  String difficulty,
  String imageUrl,
  String imageSource,
  String ingredients,
  String instructions,
  String region,
  String dietaryTags,
  String status,
  double rating,
  int reviewCount
) {}
