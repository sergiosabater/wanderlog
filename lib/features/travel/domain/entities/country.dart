import 'package:freezed_annotation/freezed_annotation.dart';

part 'country.freezed.dart';

@freezed
sealed class Country with _$Country { // <-- Añadido 'sealed' aquí
  const factory Country({
    required String id,
    required String name,
    required String tripId,
  }) = _Country;
}