# MDS ORBIT shared resource directory

The single source of truth for the 56 directory listings is `data/resources.json`.

## Add or edit a resource

Edit only the `resources` array in `data/resources.json`. Add one object using this shape:

```json
{
  "name": "Example Tool",
  "cat": "AI",
  "desc": "A short, factual description of what the service does.",
  "url": "https://example.com",
  "domain": "example.com",
  "pricing": "Freemium"
}
```

Required fields: `name`, `cat`, `desc`, `url`, `domain`.

Use one of the existing category values: `AI`, `Design`, `Productivity`, `Learning`, or `Entertainment`. Optional fields include `pricing` and `badge`.

The homepage, category listings and resource detail pages fetch this same JSON file. The resource total is calculated from the array automatically; do not maintain a separate count.

After committing the JSON change to the `main` branch, GitHub Pages publishes it and all three views read the updated list. Allow a short time for deployment and browser cache refresh.
