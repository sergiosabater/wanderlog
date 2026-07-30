import 'package:drift/drift.dart';

/// Tabla de SQLite para almacenar la información principal de los viajes.
@DataClassName('TripDTO')
class Trips extends Table {
  /// Identificador único del viaje (UUID).
  TextColumn get id => text()();

  /// Nombre del viaje.
  TextColumn get name => text()();

  /// Fecha de inicio del viaje.
  DateTimeColumn get startDate => dateTime()();

  /// Fecha de fin del viaje (opcional).
  DateTimeColumn get endDate => dateTime().nullable()();

  /// Notas o descripción general del viaje.
  TextColumn get notes => text().nullable()();

  /// Ruta de la imagen de portada guardada localmente.
  TextColumn get coverImagePath => text().nullable()();

  /// Fecha y hora de creación del registro.
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();

  /// Fecha y hora de la última actualización del registro.
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();

  @override
  Set<Column> get primaryKey => {id};
}

/// Tabla de SQLite para almacenar los países visitados dentro de un viaje.
@DataClassName('CountryDTO')
class Countries extends Table {
  /// Identificador único del país (UUID).
  TextColumn get id => text()();

  /// Nombre del país.
  TextColumn get name => text()();

  /// Identificador del viaje asociado.
  TextColumn get tripId =>
      text().references(Trips, #id, onDelete: KeyAction.cascade)();

  /// Fecha y hora de creación del registro.
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();

  /// Fecha y hora de la última actualización del registro.
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();

  @override
  Set<Column> get primaryKey => {id};
}

/// Tabla de SQLite para almacenar las ciudades visitadas dentro de un país.
@DataClassName('CityDTO')
class Cities extends Table {
  /// Identificador único de la ciudad (UUID).
  TextColumn get id => text()();

  /// Nombre de la ciudad.
  TextColumn get name => text()();

  /// Identificador del país asociado.
  TextColumn get countryId =>
      text().references(Countries, #id, onDelete: KeyAction.cascade)();

  /// Fecha y hora de creación del registro.
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();

  /// Fecha y hora de la última actualización del registro.
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();

  @override
  Set<Column> get primaryKey => {id};
}

/// Tabla de SQLite para almacenar los puntos de interés o lugares visitados.
@DataClassName('PlaceDTO')
class Places extends Table {
  /// Identificador único del lugar (UUID).
  TextColumn get id => text()();

  /// Nombre del lugar o punto de interés.
  TextColumn get name => text()();

  /// Identificador de la ciudad asociada.
  TextColumn get cityId =>
      text().references(Cities, #id, onDelete: KeyAction.cascade)();

  /// Notas o reseña sobre la visita a este lugar.
  TextColumn get notes => text().nullable()();

  /// Fecha en la que se visitó el lugar.
  DateTimeColumn get visitedDate => dateTime().nullable()();

  /// Valoración personal del lugar (ej. 1.0 a 5.0).
  RealColumn get rating => real().nullable()();

  /// Ruta de la foto del lugar guardada en almacenamiento local.
  TextColumn get photoPath => text().nullable()();

  /// Fecha y hora de creación del registro.
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();

  /// Fecha y hora de la última actualización del registro.
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();

  @override
  Set<Column> get primaryKey => {id};
}
