# Split APIs into multiple planes

## Context

In SaaS systems, the APIs are often divided into the following categories:

- APIs consumed by tenant(org) users, such as org members and org service clients, which handles resources under a
  specific tenant.
- APIs consumed by platform users, such as platform administrators and platform service clients, which handles resources
  that are not specific to any tenant but the whole platform.

These API categories deal with different concerns and should be managed separately.

## Decision

All the APIs are split into the following API planes:

- **Org API plane**: contains APIs for manipulating org level resources, can be accessed by the following actors represented as [OrgActor](../src/main/java/com/company/andy/common/model/actor/OrgActor.java):
    - Org member
    - Org service client
    - Platform supervisor on be half of an org
    - Platform service client on be half of an org
- **Platform API plane**: contains APIs for manipulating platform level resources, can be accessed by the following actors represented as [PlatformActor](../src/main/java/com/company/andy/common/model/actor/PlatformActor.java):
    - Platform supervisor
    - Platform service client
- **Device API plane**: contains APIs that are consumed by devices, the resources is the device itself, can be accessed
  by the following actors represented as [DeviceActor](../src/main/java/com/company/andy/common/model/actor/DeviceActor.java):
    - Device on be half of itself

![api planes](./image/api-plane.drawio.svg)

## Implementation

- If multiple API planes need to expose the same resource endpoint, you need to create separate Controllers and ApplicationServices for each API
  plane, and share the same domain layer.
- You might be wondering why ApplicationService layer is not shared by different API planes, the reason is that different API planes have different use cases, and the application service layer is designed to handle specific use cases. Sharing the same application service layer across different API planes would lead to a complex and hard-to-maintain codebase.
- For security, each API plane has its
  own [security configurations](../src/main/java/com/company/andy/common/security/SecurityConfiguration.java), a JWT
  token issued for one API plane cannot be used to access another API plane, except for:
    - Platform supervisor and platform service client can access **Org API plane** on behalf of an org, and the `orgId`
      should be provided in the HTTP header `x-org-id`. It is still subjected to access controls.