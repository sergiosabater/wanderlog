import 'package:freezed_annotation/freezed_annotation.dart';

part 'city.freezed.dart';

@freezed
sealed class City with _$City { // <-- Añadido 'sealed' aquí
  const factory City({
    required String id,
    required String name,
    required String countryId,
  }) = _City;
}