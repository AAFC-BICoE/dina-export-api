<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8" />
  <title>Culture label</title>
  <style>
    @page {
      size: 42mm 60mm;
      margin: 0;
    } 

    body {
      margin: 0;
      font-family: Arial, sans-serif;
      color: #111;
    }

    .label {
      position: relative;
      left: 3mm;
      width: 37.9mm;
      height: 10.5mm;
      page-break-inside: avoid;
    }

    .details {
      position: absolute;
      left: 0;
      top: 1mm;
      box-sizing: border-box;
      width: 25.4mm;
      height: 9.5mm;
      border: 0.3mm solid #888;
    }

    .type {
      position: absolute;
      top: 0.35mm;
      left: 0.8mm;
      width: 2.5mm;
      font-size: 5px;
      font-weight: bold;
      line-height: 1.25mm;
      text-align: center;
    }

    .scientific-name,
    .sample-name,
    .preparation-date {
      position: absolute;
      left: 4mm;
      margin: 0;
      white-space: nowrap;
    }

    .scientific-name {
      top: 0.7mm;
      font-size: 7px;
    }

    .sample-name {
      top: 3.2mm;
      font-size: 11px;
      font-weight: bold;
    }

    .preparation-date {
      top: 6.5mm;
      font-size: 7px;
    }

    .sample-code {
      position: absolute;
      left: 28.4mm;
      top: 1mm;
      box-sizing: border-box;
      width: 9.5mm;
      height: 9.5mm;
      border: 0.3mm solid #888;
      border-radius: 50%;
      display: table;
      text-align: center;
    }

    .sample-code-content {
      display: table-cell;
      vertical-align: middle;
      font-size: 7px;
      line-height: 1.15;
    }
  </style>
</head>
<body>
<#list elements as element>
  <#assign attributes = element.data.attributes>
  <#assign materialSampleName = (attributes.materialSampleName)!''>
  <#assign codeMatches = materialSampleName?matches(r"^([A-Za-z]+)([0-9]+)([A-Za-z]*)$")>
  <section class="label">
    <div class="details">
      <#if (attributes.materialSampleType!'') == "CULTURE_STRAIN">
        <div class="type">C<br />U<br />L<br />T<br />U<br />R<br />E</div>
      </#if>
      <p class="scientific-name">${(attributes.effectiveScientificName)!''}</p>
      <p class="sample-name">${materialSampleName}</p>
      <p class="preparation-date">${(attributes.preparationDate)!''}</p>
    </div>
    <div class="sample-code">
      <div class="sample-code-content">
        <#if codeMatches?size gt 0>
          <#assign codeParts = codeMatches[0]?groups>
          <div>${codeParts[1]}</div>
          <div>${codeParts[2]}</div>
          <#if codeParts[3]?has_content>
            <div>${codeParts[3]}</div>
          </#if>
        <#else>
          <div>${materialSampleName}</div>
        </#if>
      </div>
    </div>
  </section>
</#list>
</body>
</html>
