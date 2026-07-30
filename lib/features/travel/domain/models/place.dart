import 'package:freezed_annotation/freezed_annotation.dart';

part 'place.freezed.dart';

@freezed
sealed class Place with _$Place {
  const factory Place({
    required String id,
    required String name,
    required String cityId,
    String? notes,
    DateTime? visitedDate,
    double? rating,
    String? photoPath,
  }) = _Place;
}
