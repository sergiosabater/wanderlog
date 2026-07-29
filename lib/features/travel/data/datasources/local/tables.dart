import 'package:drift/drift.dart';

part 'tables.g.dart';

@DataClassName('TripDTO')
class Trips extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  DateTimeColumn get startDate => dateTime()();
  DateTimeColumn get endDate => dateTime().nullable()();
  TextColumn get notes => text().nullable()();
  TextColumn get coverImagePath => text().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('CountryDTO')
class Countries extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  TextColumn get tripId => text().references(Trips, #id, onDelete: KeyAction.cascade)();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('CityDTO')
class Cities extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  TextColumn get countryId => text().references(Countries, #id, onDelete: KeyAction.cascade)();

  @override
  Set<Column> get primaryKey => {id};
}

@DataClassName('PlaceDTO')
class Places extends Table {
  TextColumn get id => text()();
  TextColumn get name => text()();
  TextColumn get cityId => text().references(Cities, #id, onDelete: KeyAction.cascade)();
  TextColumn get notes => text().nullable()();
  DateTimeColumn get visitedDate => dateTime().nullable()();
  RealColumn get rating => real().nullable()();
  TextColumn get photoPath => text().nullable()();

  @override
  Set<Column> get primaryKey => {id};
}