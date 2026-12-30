use crate::models::UpdateCheckResult;
use serde_json::Value;
use std::time::Duration;

const REPO_BASE: &str = "https://github.com/UID000000001/Rayline";
const LATEST_RELEASE_API: &str = "https://api.github.com/repos/UID000000001/Rayline/releases/latest";
const WEB_LATEST_RELEASE_URL: &str = "https://github.com/UID000000001/Rayline/releases/latest";
const RELEASES_ATOM_URL: &str = "https://github.com/UID000000001/Rayline/releases.atom";

pub fn parse_version_parts(version: &str) -> Vec<u32> {
    let cleaned = version
        .trim()
        .trim_start_matches(['v', 'V'])
        .split(['-', '+'])
        .next()
        .unwrap_or("");
    if cleaned.is_empty() {
        return vec![0];
    }
    cleaned
        .split('.')
        .map(|part| {
            let digits: String = part.chars().filter(|c| c.is_ascii_digit()).collect();
            digits.parse::<u32>().unwrap_or(0)
        })
        .collect()
}

pub fn is_newer_version(remote: &str, current: &str) -> bool {
    let r = parse_version_parts(remote);
    let c = parse_version_parts(current);
    let max_len = r.len().max(c.len());
    for i in 0..max_len {
        let rv = *r.get(i).unwrap_or(&0);
        let cv = *c.get(i).unwrap_or(&0);
        if rv != cv {
            return rv > cv;
        }
    }
    let r_pre = remote.contains('-');
    let c_pre = current.contains('-');
    !r_pre && c_pre
}

fn extract_tag_from_url(url: &str) -> Option<String> {
    let marker = "/releases/tag/";
    let idx = url.find(marker)?;
    let tail = &url[idx + marker.len()..];
    let tag = tail.split(['?', '#', '"', '<']).next().unwrap_or("").trim();
    if tag.is_empty() {
        None
    } else {
        Some(tag.to_string())
    }
}

fn build_result_for_tag(
    current_version: &str,
    tag: String,
    title: Option<String>,
    notes: Option<String>,
    html_url: Option<String>,
    installer_url: Option<String>,
    installer_name: Option<String>,
    portable_url: Option<String>,
    portable_name: Option<String>,
) -> UpdateCheckResult {
    let final_title = title
        .filter(|s| !s.trim().is_empty())
        .unwrap_or_else(|| format!("折光归序 Rayline {}", tag));
    let final_notes = notes
        .filter(|s| !s.trim().is_empty())
        .unwrap_or_else(|| "前往 GitHub Release 页面查看更新详情。".into());
    let final_html_url = html_url
        .filter(|s| !s.trim().is_empty())
        .unwrap_or_else(|| format!("{}/releases/tag/{}", REPO_BASE, tag));
    let default_inst_name = format!("Rayline-{}-windows-x64-setup.exe", tag);
    let default_port_name = format!("Rayline-{}-windows-x64-portable.zip", tag);
    let final_inst_url = installer_url
        .or_else(|| Some(format!("{}/releases/download/{}/{}", REPO_BASE, tag, default_inst_name)));
    let final_inst_name = installer_name.or(Some(default_inst_name));
    let final_port_url = portable_url
        .or_else(|| Some(format!("{}/releases/download/{}/{}", REPO_BASE, tag, default_port_name)));
    let final_port_name = portable_name.or(Some(default_port_name));

    if is_newer_version(&tag, current_version) {
        UpdateCheckResult {
            status: "UPDATE_AVAILABLE".into(),
            current_version: current_version.into(),
            latest_tag: Some(tag),
            title: Some(final_title),
            release_notes: Some(final_notes),
            release_page_url: Some(final_html_url),
            windows_installer_url: final_inst_url,
            windows_installer_name: final_inst_name,
            windows_portable_url: final_port_url,
            windows_portable_name: final_port_name,
            error_message: None,
        }
    } else {
        UpdateCheckResult {
            status: "UP_TO_DATE".into(),
            current_version: current_version.into(),
            latest_tag: Some(tag),
            title: Some(final_title),
            release_notes: None,
            release_page_url: Some(final_html_url),
            windows_installer_url: final_inst_url,
            windows_installer_name: final_inst_name,
            windows_portable_url: final_port_url,
            windows_portable_name: final_port_name,
            error_message: None,
        }
    }
}

fn check_via_web_fallback(agent: &ureq::Agent, current_version: &str) -> Result<UpdateCheckResult, String> {
    let ua = format!("Rayline-Desktop/{}", current_version);

    // Fallback 1: github.com/releases/latest JSON (zero API rate limit)
    if let Ok(resp) = agent
        .get(WEB_LATEST_RELEASE_URL)
        .set("Accept", "application/json")
        .set("User-Agent", &ua)
        .call()
    {
        let final_url = resp.get_url().to_string();
        if let Ok(json) = resp.into_json::<Value>() {
            if let Some(tag) = json["tag_name"].as_str().map(|s| s.trim()).filter(|s| !s.is_empty()) {
                return Ok(build_result_for_tag(
                    current_version,
                    tag.to_string(),
                    None,
                    None,
                    None,
                    None,
                    None,
                    None,
                    None,
                ));
            }
        }
        if let Some(tag) = extract_tag_from_url(&final_url) {
            return Ok(build_result_for_tag(
                current_version,
                tag,
                None,
                None,
                None,
                None,
                None,
                None,
                None,
            ));
        }
    }

    // Fallback 2: github.com/releases.atom (zero API rate limit)
    match agent
        .get(RELEASES_ATOM_URL)
        .set("Accept", "application/atom+xml, application/xml")
        .set("User-Agent", &ua)
        .call()
    {
        Ok(resp) => {
            let xml = resp.into_string().map_err(|e| e.to_string())?;
            if let Some(tag) = extract_tag_from_url(&xml) {
                return Ok(build_result_for_tag(
                    current_version,
                    tag,
                    None,
                    None,
                    None,
                    None,
                    None,
                    None,
                    None,
                ));
            }
            Err("解析 Releases Atom 失败".into())
        }
        Err(e) => Err(e.to_string()),
    }
}

pub fn check_github_release(current_version: &str) -> UpdateCheckResult {
    let agent = ureq::AgentBuilder::new()
        .timeout_connect(Duration::from_secs(7))
        .timeout_read(Duration::from_secs(10))
        .build();

    let api_res = agent
        .get(LATEST_RELEASE_API)
        .set("Accept", "application/vnd.github+json")
        .set("User-Agent", &format!("Rayline-Desktop/{}", current_version))
        .call();

    match api_res {
        Ok(resp) => {
            if let Ok(json) = resp.into_json::<Value>() {
                let tag = json["tag_name"].as_str().unwrap_or("").trim().to_string();
                if !tag.is_empty() {
                    let title = json["name"].as_str().map(|s| s.to_string());
                    let notes = json["body"].as_str().map(|s| s.to_string());
                    let html_url = json["html_url"].as_str().map(|s| s.to_string());

                    let mut installer_url: Option<String> = None;
                    let mut installer_name: Option<String> = None;
                    let mut portable_url: Option<String> = None;
                    let mut portable_name: Option<String> = None;

                    if let Some(assets) = json["assets"].as_array() {
                        for a in assets {
                            let name = a["name"].as_str().unwrap_or("");
                            let lower = name.to_ascii_lowercase();
                            let dl = a["browser_download_url"].as_str().map(|s| s.to_string());
                            if lower.ends_with(".exe") && installer_url.is_none() {
                                installer_name = Some(name.to_string());
                                installer_url = dl;
                            } else if lower.contains("windows") && lower.ends_with(".zip") && portable_url.is_none() {
                                portable_name = Some(name.to_string());
                                portable_url = dl;
                            }
                        }
                    }

                    return build_result_for_tag(
                        current_version,
                        tag,
                        title,
                        notes,
                        html_url,
                        installer_url,
                        installer_name,
                        portable_url,
                        portable_name,
                    );
                }
            }
        }
        Err(ureq::Error::Status(404, _)) => {
            return UpdateCheckResult {
                status: "UP_TO_DATE".into(),
                current_version: current_version.into(),
                latest_tag: Some(format!("v{}", current_version)),
                title: None,
                release_notes: None,
                release_page_url: None,
                windows_installer_url: None,
                windows_installer_name: None,
                windows_portable_url: None,
                windows_portable_name: None,
                error_message: None,
            };
        }
        Err(_) => {
            // Fall through to zero-rate-limit github.com web fallback (handles 403/429 on shared IPs)
        }
    }

    match check_via_web_fallback(&agent, current_version) {
        Ok(res) => res,
        Err(err) => UpdateCheckResult {
            status: "ERROR".into(),
            current_version: current_version.into(),
            latest_tag: None,
            title: None,
            release_notes: None,
            release_page_url: None,
            windows_installer_url: None,
            windows_installer_name: None,
            windows_portable_url: None,
            windows_portable_name: None,
            error_message: Some(format!("无法连接 GitHub（{}），请检查网络或手动前往发布页查看", err)),
        },
    }
}
