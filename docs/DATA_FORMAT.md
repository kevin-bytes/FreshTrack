# CSV data formats

All CSV files are UTF-8, comma separated, with one header row. Decimals use a dot (`12.5`).
Text values must not contain commas. Sample files live in `src/main/resources/data/`.

> All temperatures and rates are **approximate** and for demonstration only.
> Rows marked `PLACEHOLDER` still need a real value and a source.

## `produce.csv` – produce settings

| Column | Type | Meaning |
|---|---|---|
| `name` | text | Produce name, must match a Produce subclass: `Tomato`, `Yam`, `Maize`, `Mango` |
| `ideal_min_c` | decimal | Lowest ideal storage temperature in °C |
| `ideal_max_c` | decimal | Highest ideal storage temperature in °C |
| `base_rate_per_hour` | decimal | Freshness points (out of 100) lost per hour inside the ideal range |
| `source` | text | Where the numbers came from (guide, paper or website) |

## `sample-scenario.csv` – saved scenarios (journeys)

One row per **leg**. Rows with the same `scenario` value form one journey, in `leg_order`.

| Column | Type | Meaning |
|---|---|---|
| `scenario` | text | Name of the scenario, shown in the UI |
| `produce` | text | Produce name, as in `produce.csv` |
| `quantity_kg` | decimal | Batch size in kilograms |
| `origin` | text | Where the batch comes from, e.g. `Techiman` |
| `leg_order` | whole number | 1 for the first leg, 2 for the next, and so on |
| `leg_kind` | `transport` or `storage` | Whether this leg is on a vehicle or in a store |
| `leg_type` | text | `Open truck`, `Refrigerated truck`, `Warehouse` or `Cold room` |
| `leg_hours` | whole number | How many hours the leg lasts |

`ResultsExporter.read` loads the **first** scenario in the file. Its rows must be in `leg_order` (1, 2, 3, ...). It rejects a row with the wrong number of columns, an unknown `leg_kind` or `leg_type`, a `leg_hours` that is not a whole number above 0, or a `leg_order` out of sequence, and names the line number in the error.

## Exported results (`results/<name>.csv`)

Written by `ResultsExporter.write`. One row per simulated hour. The `results/` folder is git-ignored.

| Column | Type | Meaning |
|---|---|---|
| `hour` | whole number | Hours since the start (0 = start) |
| `temperature_c` | decimal | Temperature during that hour in °C |
| `freshness` | decimal | Freshness from 100 (fresh) to 0 (spoiled) |

Decimals are rounded to at most 2 places, e.g. `0,25.0,100.0` or `3,28.46,97.12`.
