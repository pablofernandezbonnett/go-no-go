import '../models/batch_item_payload.dart';

final _parsedItems = Expando<List<BatchItemPayload>>();

List<BatchItemPayload> batchItemsFromDecodedJson(Object? decodedJson) {
  final rawItems = _asMap(decodedJson)['items'];
  if (rawItems is! List) {
    return const <BatchItemPayload>[];
  }
  return _parsedItems[rawItems] ??= List.unmodifiable(
    rawItems.map((entry) => BatchItemPayload.fromJson(_asMap(entry))),
  );
}

String batchGeneratedAtFromDecodedJson(Object? decodedJson) {
  final root = _asMap(decodedJson);
  final value = root['generated_at'];
  return value == null ? '' : value.toString();
}

Map<String, dynamic> _asMap(Object? value) {
  if (value is Map<String, dynamic>) {
    return value;
  }
  if (value is Map) {
    final mapped = <String, dynamic>{};
    for (final entry in value.entries) {
      mapped[entry.key.toString()] = entry.value;
    }
    return mapped;
  }
  return const <String, dynamic>{};
}
