![A red banner that says "P2 PVP"](https://cdn.modrinth.com/data/cached_images/bf40a60d2981e5c5cf4aeb54888df78d7feb945d_0.webp)
PerPlayer PVP _(or P2 PVP for short)_ is a simple plugin that ensures that both parties consent to PVP before it can commence.

# Features
* Toggling own PVP
* Toggling others PVP
* Toggleable modes (receiving or shared)
* Easy onboarding for players by default

![A red banner that says "Usage"](https://cdn.modrinth.com/data/cached_images/77a855f9581674289bdf69adef6350e0830d0600_0.webp)
## Toggle PVP
In order to toggle PVP simply run the `/pvpToggle` command with your choice of PVP being either true or false (true: on, false: off).<br/>

---
**Toggling others PVP**<br/>
You can toggle PVP for other players using the same `/pvpToggle <true|false>` command from above but by prepending a username onto the end so it becomes `/pvpToggle <true|false> <username>`.<br/>
_Note: This currently only works with players that are online, offline player support is soon™_<br/>
_Permission required: `p2pvp.edit` while notifying players with `p2pvp.edit.invisible` doing so without notification_

## Edit Config
Config can be edited using the `/pvpManage` command followed by the option to edit or `reload`to load the config from the plugins `config.yml` file. The syntax for the command is as follows:<br/>
* Loading from `config.yml`: `/pvpManage reload`
* Viewing the current value of a config: `/pvpManage <option>`
* Set the value of a config: `/pvpManage <option> <value>` _(Value should autocomplete depending on the option)_<br/>

_Permission required: `p2pvp.manage`_

![A red banner that says "Config"](https://cdn.modrinth.com/data/cached_images/8c79c17c948a9b7b9b683318d1fe1db2420325d4_0.webp)
All configuration options can be modified with the `/pvpManage` command or via editing the file in the plugin's folder.
## Mode
The mode determines how the mod should behave when one player attacks another. Can be one of the following:
* receiving
* shared<br/>

_Default: `shared`_

And this table determines whether the attack will go through in that mode
Mode|Attacker|Victim|Allowed?
---|---|---|---
receiving|❌|✅|✅
receiving|✅|❌|❌
receiving|✅|✅|✅
|||
shared|❌|✅|❌
shared|✅|❌|❌
shared|✅|✅|✅

## Default
This decides whether the user should be opted into PVP without having to choose.<br/>
_Default: `false`_

## Greeter
Whether players should be made aware of the plugins presence when first joining the server.<br/>
_Default: `true`_<br/>
_Note: This is actually `greeter.enabled`. There is also `greeter.message` to configure what the greeter says however this can only be edited by the file_

![A red banner that says "Permissions"](https://cdn.modrinth.com/data/cached_images/1f4e4e2ed9e40d45eaa7721fb71ee03e1ee9a1a4.png)
All permissions below are prefixed with `p2pvp.` and are all lowercase.

## Manage
Grants access to editing the config via the `/pvpManage` command.<br/>
_Default: op_

## Edit
Allows editing of other players pvp status, players will be notified when this happens to them unless you have`p2pvp.edit.invisible`.<br/>
_Default: op_

## Set
Lets players set their own PVP preference.<br/>
_Default: true_