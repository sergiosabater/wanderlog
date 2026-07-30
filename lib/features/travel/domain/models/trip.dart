import 'package:freezed_annotation/freezed_annotation.dart';

part 'trip.freezed.dart';

@freezed
sealed class Trip with _$Trip {
  const factory Trip({
    required String id,
    required String name,
    required DateTime startDate,
    DateTime? endDate,
    String? notes,
    String? coverImagePath,
  }) = _Trip;
}
